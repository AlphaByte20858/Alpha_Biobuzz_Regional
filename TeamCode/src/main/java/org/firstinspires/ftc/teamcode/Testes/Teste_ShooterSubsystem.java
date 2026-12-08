package org.firstinspires.ftc.teamcode.Testes;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.robotcore.external.Telemetry;

/**
 * Controle de velocidade do shooter (um motor, mtShooter).
 * Dois modos, trocáveis em runtime: NATIVE_PIDF (loop do Control Hub) e CUSTOM_PIDF (loop nosso).
 * Convenção: velocidade POSITIVA = sentido de lançar (ver ShooterConfig.SHOOTER_REVERSED).
 */
public class Teste_ShooterSubsystem {

    public enum Mode { NATIVE_PIDF, CUSTOM_PIDF }

    private final DcMotorEx motor;
    private final VoltageSensor voltageSensor;
    private final boolean voltageSensorByName;
    private final DcMotorEx rolete; // contra-rolete (null se não configurado)
    private double lastRoletePower = Double.NaN;
    private final ElapsedTime timer = new ElapsedTime();

    private Mode mode = Mode.CUSTOM_PIDF;
    private boolean enabled = false;
    private boolean openLoop = false;

    // estado do custom
    private double integralSum = 0.0;
    private double filteredVelocity = 0.0;
    private double lastFilteredVelocity = 0.0;
    private double lastTime = 0.0;
    private boolean firstUpdate = true;

    // tensão da bateria (filtrada)
    private double filteredVoltage = 12.0;
    private double lastVoltageReadTime = -1.0;

    // últimos ganhos nativos enviados (só reenvia ao hub se mudarem)
    private double appliedP = Double.NaN, appliedI = Double.NaN, appliedD = Double.NaN, appliedF = Double.NaN;

    public Teste_ShooterSubsystem(HardwareMap hw, String motorName) {
        this(hw, motorName, null);
    }

    /** roleteName: motor do contra-rolete, que liga/desliga junto com o shooter (null = sem rolete). */
    public Teste_ShooterSubsystem(HardwareMap hw, String motorName, String roleteName) {
        motor = hw.get(DcMotorEx.class, motorName);
        // Lê a tensão do hub onde o shooter está (nome em ShooterConfig.VOLTAGE_SENSOR_NAME)
        VoltageSensor found = null;
        String sensorName = Teste_ShooterConfig.VOLTAGE_SENSOR_NAME;
        if (sensorName != null && !sensorName.isEmpty()) {
            try {
                found = hw.get(VoltageSensor.class, sensorName);
            } catch (IllegalArgumentException e) {
                found = null; // nome não existe na configuração
            }
        }
        voltageSensorByName = (found != null);
        voltageSensor = voltageSensorByName ? found : hw.voltageSensor.iterator().next();
        motor.setDirection(Teste_ShooterConfig.SHOOTER_REVERSED
                ? DcMotorSimple.Direction.REVERSE
                : DcMotorSimple.Direction.FORWARD);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        if (roleteName != null && !roleteName.isEmpty()) {
            rolete = hw.get(DcMotorEx.class, roleteName);
            rolete.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
            rolete.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            rolete.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        } else {
            rolete = null;
        }

        setMode(Mode.CUSTOM_PIDF);
    }

    public void setMode(Mode newMode) {
        mode = newMode;
        motor.setPower(0);
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        if (mode == Mode.NATIVE_PIDF) {
            motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            appliedP = Double.NaN; // força reenvio dos ganhos
            applyNativePIDFIfChanged();
        } else {
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }
        resetCustomPIDF();
    }

    public Mode getMode() { return mode; }

    public void setEnabled(boolean on) {
        if (on == enabled) return;
        enabled = on;
        openLoop = false;
        resetCustomPIDF();
        if (!on) motor.setPower(0);
        updateRolete();
    }

    public boolean isEnabled() { return enabled; }

    /** Potência direta (sem PID), ex: pra desentalar. Negativo = sentido contrário ao de lançar. */
    public void runOpenLoop(double power) {
        enabled = false;
        openLoop = true;
        motor.setPower(power);
        updateRolete(); // enabled = false -> rolete desliga
    }

    public void stop() {
        enabled = false;
        openLoop = false;
        resetCustomPIDF();
        motor.setPower(0);
        updateRolete();
    }

    /** Chame uma vez por loop. */
    public void update() {
        updateVoltage(timer.seconds());
        updateRolete();
        if (!enabled) {
            if (openLoop) { // soltou o botão de open loop
                motor.setPower(0);
                openLoop = false;
            }
            return;
        }
        if (mode == Mode.NATIVE_PIDF) updateNative();
        else updateCustom();
    }

    private void updateNative() {
        applyNativePIDFIfChanged();
        motor.setVelocity(Teste_ShooterConfig.targetTicksPerSec());
    }

    private void applyNativePIDFIfChanged() {
        if (appliedP != Teste_ShooterConfig.NATIVE_kP || appliedI != Teste_ShooterConfig.NATIVE_kI
                || appliedD != Teste_ShooterConfig.NATIVE_kD || appliedF != Teste_ShooterConfig.NATIVE_kF) {
            motor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(
                    Teste_ShooterConfig.NATIVE_kP, Teste_ShooterConfig.NATIVE_kI,
                    Teste_ShooterConfig.NATIVE_kD, Teste_ShooterConfig.NATIVE_kF));
            appliedP = Teste_ShooterConfig.NATIVE_kP;
            appliedI = Teste_ShooterConfig.NATIVE_kI;
            appliedD = Teste_ShooterConfig.NATIVE_kD;
            appliedF = Teste_ShooterConfig.NATIVE_kF;
        }
    }

    private void resetCustomPIDF() {
        integralSum = 0.0;
        firstUpdate = true;
    }

    private void updateCustom() {
        double now = timer.seconds();
        double raw = motor.getVelocity(); // ticks/s, positivo = lançar

        if (firstUpdate) {
            filteredVelocity = raw;
            lastFilteredVelocity = raw;
            lastTime = now;
            firstUpdate = false;
            return;
        }

        double dt = now - lastTime;
        if (dt <= 0) return;

        double alpha = clamp(Teste_ShooterConfig.VELOCITY_FILTER_ALPHA, 0.01, 1.0);
        filteredVelocity = alpha * raw + (1.0 - alpha) * filteredVelocity;

        double target = Teste_ShooterConfig.targetTicksPerSec();
        if (target <= 0) {
            motor.setPower(0);
            resetCustomPIDF();
            return;
        }

        double error = target - filteredVelocity;

        // Feedforward: leva o motor perto do ponto de operação
        double feedforward = Teste_ShooterConfig.kS + Teste_ShooterConfig.kV * target;

        // P
        double p = Teste_ShooterConfig.CUSTOM_kP * error;

        // I com anti-windup (limita a contribuição, em potência)
        double i = 0.0;
        if (Teste_ShooterConfig.CUSTOM_kI > 0) {
            double sumLimit = Teste_ShooterConfig.CUSTOM_INTEGRAL_LIMIT / Teste_ShooterConfig.CUSTOM_kI;
            integralSum = clamp(integralSum + error * dt, -sumLimit, sumLimit);
            i = Teste_ShooterConfig.CUSTOM_kI * integralSum;
        } else {
            integralSum = 0.0;
        }

        // D sobre a MEDIÇÃO (evita derivative kick)
        double d = -Teste_ShooterConfig.CUSTOM_kD * (filteredVelocity - lastFilteredVelocity) / dt;

        double output = feedforward + p + i + d;

        // Compensação de tensão: mesma "voltagem pedida" com a bateria caindo
        if (Teste_ShooterConfig.VOLTAGE_COMP_ENABLED) {
            output *= Teste_ShooterConfig.NOMINAL_VOLTAGE / filteredVoltage;
        }

        // Flywheel só empurra pra frente: sem potência negativa
        motor.setPower(clamp(output, 0.0, 1.0));

        lastFilteredVelocity = filteredVelocity;
        lastTime = now;
    }

    /** Lê a tensão a cada VOLTAGE_READ_INTERVAL_MS (cada leitura é uma chamada ao hub) e filtra. */
    private void updateVoltage(double now) {
        boolean first = lastVoltageReadTime < 0;
        if (first || (now - lastVoltageReadTime) * 1000.0 >= Teste_ShooterConfig.VOLTAGE_READ_INTERVAL_MS) {
            double v = voltageSensor.getVoltage();
            if (v > 5.0) { // ignora leitura absurda
                double a = clamp(Teste_ShooterConfig.VOLTAGE_FILTER_ALPHA, 0.01, 1.0);
                filteredVoltage = first ? v : a * v + (1.0 - a) * filteredVoltage;
            }
            lastVoltageReadTime = now;
        }
    }

    public double getBatteryVoltage() { return filteredVoltage; }

    /** Contra-rolete: segue o estado do shooter (liga junto, desliga junto). Só envia ao hub se mudar. */
    private void updateRolete() {
        if (rolete == null) return;
        double desired = (enabled && Teste_ShooterConfig.ROLETE_ENABLED) ? Teste_ShooterConfig.ROLETE_POWER : 0.0;
        if (desired != lastRoletePower) {
            rolete.setPower(desired);
            lastRoletePower = desired;
        }
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    public double getCurrentRPM() {
        return (motor.getVelocity() / Teste_ShooterConfig.TICKS_PER_REV / Teste_ShooterConfig.EXTERNAL_GEAR_RATIO) * 60.0;
    }

    public boolean isAtSpeed(double toleranceRPM) {
        return Math.abs(getCurrentRPM() - Teste_ShooterConfig.TARGET_RPM) <= toleranceRPM;
    }

    /** Só pra bancada, só no modo CUSTOM: corta a potência pela metade enquanto chamado. */
    public void simulateDisturbance() {
        if (mode == Mode.CUSTOM_PIDF && enabled) {
            motor.setPower(motor.getPower() * 0.5);
        }
    }

    public void sendTelemetry(Telemetry telemetry) {
        telemetry.addData("Shooter modo", mode);
        telemetry.addData("Shooter ligado", enabled);
        telemetry.addData("RPM alvo", "%.0f", Teste_ShooterConfig.TARGET_RPM);
        telemetry.addData("RPM atual", "%.0f", getCurrentRPM());
        telemetry.addData("Na velocidade?", isAtSpeed(Teste_ShooterConfig.AT_SPEED_TOLERANCE_RPM));
        telemetry.addData("Power", "%.3f", motor.getPower());
        telemetry.addData("Rolete", rolete == null ? "não configurado" : String.format("%.2f", Double.isNaN(lastRoletePower) ? 0.0 : lastRoletePower));
        telemetry.addData("Bateria (V)", "%.2f", filteredVoltage);
        telemetry.addData("Sensor de tensão", voltageSensorByName ? Teste_ShooterConfig.VOLTAGE_SENSOR_NAME : "NOME NÃO ACHADO (usando 1º hub)");
    }
}