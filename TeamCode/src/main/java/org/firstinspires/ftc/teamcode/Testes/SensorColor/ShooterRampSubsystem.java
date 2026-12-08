package org.firstinspires.ftc.teamcode.Testes.SensorColor;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * Controla a rampa do shooter (barra dentada + pinhão movido pelo servo goBILDA Super Speed).
 * O sensor de cor fica na rampa: Pollen é sempre amarelo (7,1cm), Nectar é vermelho OU azul
 * (9,1cm, cor da aliança). Quando um Nectar PASSA pelo sensor, o servo move a rampa pra trás
 * pra liberar o lançamento da bola maior.
 */
public class ShooterRampSubsystem {

    private final NormalizedColorSensor colorSensor;
    private final Servo rampServo;

    // Posições do servo — ajustar testando no robô
    public static double RAMP_CLOSED_POS = 0.0; // posição normal (pollen passa)
    public static double RAMP_OPEN_POS = 0.35;  // posição recuada (libera nectar)

    // Limiares de cor — ajustar com valores reais do sensor no ambiente da mesa/campo
    private static final float MIN_SATURATION = 0.3f;
    private static final float RED_HUE_MAX = 30f;
    private static final float RED_HUE_MIN = 330f;
    private static final float BLUE_HUE_MIN = 190f;
    private static final float BLUE_HUE_MAX = 250f;

    // Guarda o estado do frame anterior, pra detectar a TRANSIÇÃO (passou),
    // e não o nível (está passando agora)
    private boolean wasNectarPresent = false;

    // Controle do pulso da rampa: abre, espera um pouquinho, fecha sozinha —
    // tudo sem bloquear o loop() (nada de Thread.sleep aqui)
    private final ElapsedTime rampTimer = new ElapsedTime();
    private boolean rampOpen = false;
    public static double RAMP_OPEN_DURATION_SEC = 0.5; // ajustar testando no robô (máx ~1s)

    public ShooterRampSubsystem(HardwareMap hardwareMap) {
        colorSensor = hardwareMap.get(NormalizedColorSensor.class, "colorSensor");
        rampServo = hardwareMap.get(Servo.class, "rampServo");
        rampServo.setPosition(RAMP_CLOSED_POS);
    }

    /**
     * Chamar isso toda iteração do loop() do OpMode.
     * Só aciona o servo no instante exato em que o Nectar aparece (borda de subida),
     * não enquanto ele continua na frente do sensor.
     */
    public void update() {
        boolean nectarPresentNow = isNectarDetected();

        // Detectou a borda de subida (passou um Nectar) -> abre a rampa na hora
        if (nectarPresentNow && !wasNectarPresent) {
            openRamp();
        }
        wasNectarPresent = nectarPresentNow;

        // Rampa aberta há tempo suficiente -> fecha sozinha, sem travar o loop
        if (rampOpen && rampTimer.seconds() >= RAMP_OPEN_DURATION_SEC) {
            closeRamp();
        }
    }

    private boolean isNectarDetected() {
        NormalizedRGBA colors = colorSensor.getNormalizedColors();
        float[] hsv = new float[3];
        android.graphics.Color.colorToHSV(colors.toColor(), hsv);

        float hue = hsv[0];

        float saturation = hsv[1];

        if (saturation < MIN_SATURATION) return false; // nada relevante na frente do sensor a agregado

        boolean isRed = (hue <= RED_HUE_MAX || hue >= RED_HUE_MIN);
        boolean isBlue = (hue >= BLUE_HUE_MIN && hue <= BLUE_HUE_MAX);

        return isRed || isBlue;
    }

    private void openRamp() {
        rampServo.setPosition(RAMP_OPEN_POS);
        rampTimer.reset();
        rampOpen = true;
    }

    private void closeRamp() {
        rampServo.setPosition(RAMP_CLOSED_POS);
        rampOpen = false;
    }
}