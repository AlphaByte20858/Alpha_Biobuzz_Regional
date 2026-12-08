package org.firstinspires.ftc.teamcode.Testes.SensorColor;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;

/**
 * OpMode só pra calibração: mostra hue/saturation em tempo real e guarda o
 * min/max vistos na sessão. Rodar uma vez pra cada tipo de objeto (nada,
 * pollen, nectar vermelho, nectar azul), resetando entre cada teste.
 */
@TeleOp(name = "Calibrar Sensor de Cor", group = "Calibracao")
public class ColorSensorCalibrationOpMode extends LinearOpMode {

    private NormalizedColorSensor colorSensor;

    // Extremos vistos desde o último reset
    private float minHue = 360f, maxHue = 0f;
    private float minSat = 1f, maxSat = 0f;

    @Override
    public void runOpMode() {
        colorSensor = hardwareMap.get(NormalizedColorSensor.class, "colorSensor");

        telemetry.addLine("Passe UM tipo de objeto de cada vez na frente do sensor.");
        telemetry.addLine("Segure X (gamepad1) pra resetar o min/max entre os testes.");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            NormalizedRGBA colors = colorSensor.getNormalizedColors();
            float[] hsv = new float[3];
            android.graphics.Color.colorToHSV(colors.toColor(), hsv);
            float hue = hsv[0];
            float saturation = hsv[1];

            if (gamepad1.x) {
                minHue = 360f; maxHue = 0f;
                minSat = 1f; maxSat = 0f;
            }

            minHue = Math.min(minHue, hue);
            maxHue = Math.max(maxHue, hue);
            minSat = Math.min(minSat, saturation);
            maxSat = Math.max(maxSat, saturation);

            telemetry.addData("Hue agora", "%.1f", hue);
            telemetry.addData("Saturation agora", "%.2f", saturation);
            telemetry.addLine();
            telemetry.addData("Hue min / max (sessao)", "%.1f / %.1f", minHue, maxHue);
            telemetry.addData("Sat min / max (sessao)", "%.2f / %.2f", minSat, maxSat);
            telemetry.update();
        }
    }
}
