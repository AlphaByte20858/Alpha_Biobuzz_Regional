package org.firstinspires.ftc.teamcode.Testes;

import com.bylazar.configurables.annotations.Configurable;

@Configurable
public class Teste_ShooterConfig {



    public static boolean SHOOTER_REVERSED = true;

    // ---- Física do sistema ----
    public static double TICKS_PER_REV = 28.0;
    public static double EXTERNAL_GEAR_RATIO = 1.0;   // voltas do motor por volta do flywheel (1 = direto)
    public static double MAX_FREE_SPEED_RPM = 6000.0; // do motor, sem carga
    // Limite do MOTOR em ticks/s (não depende da relação externa). Não editar.
    public static double MAX_TICKS_PER_SEC = (MAX_FREE_SPEED_RPM / 60.0) * TICKS_PER_REV;

    // ---- Feedforward (usado no custom) ----
    public static double kS = 0.05;
    public static double kV = 0.0003571429; // ponto de partida, refine empiricamente

    // ---- PIDF nativo (RUN_USING_ENCODER) ----
    public static double NATIVE_kP = 15.0;
    public static double NATIVE_kI = 0.0;
    public static double NATIVE_kD = 5.0;
    public static double NATIVE_kF = 32767.0 / MAX_TICKS_PER_SEC;

    public static double BLOCK_OPEN_MARGIN_RPM = 3000;
    public static double BLOCK_CLOSE_DROP_RPM = 1;

    // ---- PIDF custom ----
    public static double CUSTOM_kP = 0.6;
    public static double CUSTOM_kI = 0.00001;
    public static double CUSTOM_kD = 0.0000004;
    public static double CUSTOM_INTEGRAL_LIMIT = 0.2;
    public static double VELOCITY_FILTER_ALPHA = 0.5;


    public static String VOLTAGE_SENSOR_NAME = "Expansion Hub 2";
    public static boolean VOLTAGE_COMP_ENABLED = false;
    public static double NOMINAL_VOLTAGE = 12.5;
    public static double VOLTAGE_FILTER_ALPHA = 0.2;
    public static double VOLTAGE_READ_INTERVAL_MS = 100;

    // ---- Alvo e disparo ----
    public static double TARGET_RPM = 1400;
    public static double AT_SPEED_TOLERANCE_RPM = 100.0;
    public static boolean FEED_GATE_ENABLED = true;    // só alimenta (transmi) com RPM dentro da tolerância


    public static boolean ROLETE_ENABLED = true;
    public static double ROLETE_POWER = 0.9;


    public static double targetTicksPerSec() {
        return (TARGET_RPM / 60.0) * TICKS_PER_REV * EXTERNAL_GEAR_RATIO;
    }
}

