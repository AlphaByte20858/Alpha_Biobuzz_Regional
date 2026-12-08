package org.firstinspires.ftc.teamcode.Testes.SensorColor;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * Teste rápido: quando o sensor detecta que algo VERDE passou (borda de subida),
 * move o servo. Sem subsystem, sem classe separada — só pra validar o conceito.
 */
@TeleOp(name = "Teste Borda Verde", group = "Teste")
public class TesteBordaVerdeOpMode extends LinearOpMode {

    private NormalizedColorSensor colorSensor;
    private Servo servo;

    // Ajustar depois de olhar os valores reais na tela (igual fizemos com hue/sat)
    private static final float GREEN_HUE_MIN = 0f;
    private static final float GREEN_HUE_MAX = 180f;
    private static final float MIN_SATURATION = 0.3f;

    private static final double SERVO_CLOSED_POS = 0.0;
    private static final double SERVO_OPEN_POS = 0.35;
    private static final double OPEN_DURATION_SEC = 0.2;

    private boolean wasGreenPresent = false;
    private boolean servoOpen = false;
    private final ElapsedTime servoTimer = new ElapsedTime();

    @Override
    public void runOpMode() {
        colorSensor = hardwareMap.get(NormalizedColorSensor.class, "colorSensor");
        servo = hardwareMap.get(Servo.class, "rampServo");
        servo.setPosition(SERVO_CLOSED_POS);

        telemetry.addLine("Pronto. Passe alg" +
                ",o verde na frente do sensor.");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            boolean greenNow = isGreenDetected();

            // Borda de subida: só dispara no instante em que passou de "sem verde" pra "com verde"
            if (greenNow && !wasGreenPresent) {
                servo.setPosition(SERVO_OPEN_POS);
                servoTimer.reset();
                servoOpen = true;
            }
            wasGreenPresent = greenNow;

            // Fecha sozinho depois do tempo, sem travar o loop
            if (servoOpen && servoTimer.seconds() >= OPEN_DURATION_SEC) {
                servo.setPosition(SERVO_CLOSED_POS);
                servoOpen = false;
            }

            telemetry.addData("Verde detectado agora", greenNow);
            telemetry.addData("Servo aberto", servoOpen);
            telemetry.update();
        }
    }

    private boolean isGreenDetected() {
        NormalizedRGBA colors = colorSensor.getNormalizedColors();
        float[] hsv = new float[3];
        android.graphics.Color.colorToHSV(colors.toColor(), hsv);
        float hue = hsv[0];
        float saturation = hsv[1];

        if (saturation < MIN_SATURATION) return false;
        return hue >= GREEN_HUE_MIN && hue <= GREEN_HUE_MAX;
    }
}