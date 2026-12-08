package org.firstinspires.ftc.teamcode.Testes.Autoo;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.*;   // sequential, parallel
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.hardware.robot.Subsytems.ServoConfig;
import org.firstinspires.ftc.teamcode.Testes.Teste_ShooterSubsystem;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;


@Disabled
//@Autonomous(name = "Auto", group = "Autonomous")
public class Auto extends LinearOpMode {

    private Follower follower;
    private Teste_ShooterSubsystem shooter;
    private DcMotorEx mtIntake, mtTransmi;
    private Servo srvBlock, srvFlowerLt, srvFlowerRt;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(83.6645, 133.2378, -90);
    private final Pose path1 = poseFactory.of(46.0931, 118.4326, 90);
    private final Pose path1Control1 = poseFactory.of(61.9927, 105.6474, 0);
    private final Pose point2 = poseFactory.of(46.8759, 129.5318, 90);
    private final Pose point3 = poseFactory.of(46.7695, 124.02, 90);
    private final Pose point4 = poseFactory.of(46.8122, 129.4248, 90);
    private final Pose point5Start = poseFactory.of(46.8122, 129.4248, 90);
    private final Pose point5 = poseFactory.of(81.5022, 99.836, -90);
    private final Pose point6Start = poseFactory.of(81.5022, 99.836, -90);
    private final Pose point6 = poseFactory.of(79.5222, 18.3712, 85);

    //  Tempos (em milissegundos)

    private static final long PRELOAD_SPINUP_MS    = 1500; // shooter ligado antes de alimentar (preload)
    private static final long PRELOAD_FEED_MS      = 3000; // intake + transmissão ligados (preload)
    private static final long WAIT_BEFORE_PATH2_MS = 1000; // espera antes de abaixar a flower e ir pro path 2
    private static final long WAIT_BEFORE_PATH3_MS = 2000; // espera antes do path 3
    private static final long WAIT_BEFORE_PATH5_MS = 1000; // espera antes de desligar tudo e ir pro path 5
    private static final long FINAL_SPINUP_MS      = 2000; // lançamento final: shooter sozinho antes de alimentar (1.5 a 2 s)

    //  Potencias (mesmas do TeleOp)
    private static final double INTAKE_POWER  = -0.5;
    private static final double TRANSMI_POWER = -0.8;

    //  Posicoes dos Servos

    private static final double FLOWER_LT_UP   = 0.7; // <-- FLOWER LT levantado (posição padrão)
    private static final double FLOWER_LT_DOWN = 0.3; // <-- FLOWER LT abaixado (intake da flower ativo)
    private static final double FLOWER_RT_UP   = 0.7; // <--  FLOWER RT levantado (posição padrão)
    private static final double FLOWER_RT_DOWN = 0.3; // <--  FLOWER RT abaixado (intake da flower ativo)
    private static final double BLOCK_ACTIVE   = 0.7; // <-- SRV BLOCK ativado (coletando)
    private static final double BLOCK_RELEASED = 0.3; // <-- SRV BLOCK desativado (antes do lançamento final)


    //  Açoes (cada uma é um passo que pode ser colocado na rotina
    private Command shooterOn()  { return instant(() -> shooter.setEnabled(true)); }
    private Command shooterOff() { return instant(() -> shooter.setEnabled(false)); }
    private Command intakeOn()   { return instant(() -> mtIntake.setPower(INTAKE_POWER)); }
    private Command intakeOff()  { return instant(() -> mtIntake.setPower(0)); }
    private Command transmiOn()  { return instant(() -> mtTransmi.setPower(TRANSMI_POWER)); }
    private Command transmiOff() { return instant(() -> mtTransmi.setPower(0)); }

    private Command flowerDown() {
        return instant(() -> {
            srvFlowerLt.setPosition(FLOWER_LT_DOWN);
            srvFlowerRt.setPosition(FLOWER_RT_DOWN);
        });
    }

    private Command flowerUp() {
        return instant(() -> {
            srvFlowerLt.setPosition(FLOWER_LT_UP);
            srvFlowerRt.setPosition(FLOWER_RT_UP);
        });
    }

    private Command blockActive()   { return instant(() -> srvBlock.setPosition(BLOCK_ACTIVE)); }
    private Command blockReleased() { return instant(() -> srvBlock.setPosition(BLOCK_RELEASED)); }

    //  Rotina que é lida de cima pra baixo
    public Command autoRoutine() {
        return sequential(
                // ---- Antes do path 1: lança o preload ----
                shooterOn(),
                waitMs(PRELOAD_SPINUP_MS),
                intakeOn(),
                transmiOn(),
                waitMs(PRELOAD_FEED_MS),
                intakeOff(),
                transmiOff(),
                shooterOff(),

                follow(follower, path1()),

                // ---- Antes do path 2: espera, abaixa a flower; no path 2 liga block, intake e transmissão ----
                waitMs(WAIT_BEFORE_PATH2_MS),
                flowerDown(),
                parallel(
                        follow(follower, path2()),
                        blockActive(),
                        intakeOn(),
                        transmiOn()
                ),

                // ---- Antes do path 3: espera 2 s (sistemas continuam ligados) ----
                waitMs(WAIT_BEFORE_PATH3_MS),
                follow(follower, path3()),

                // ---- Path 4: mesmo esquema do path 2 ----
                parallel(
                        follow(follower, path4()),
                        blockActive(),
                        intakeOn(),
                        transmiOn()
                ),

                // ---- Antes do path 5: espera, desliga intake e transmissão, levanta a flower ----
                waitMs(WAIT_BEFORE_PATH5_MS),
                intakeOff(),
                transmiOff(),
                flowerUp(),
                follow(follower, path5()),

                // ---- Path 6 + lançamento final: shooter liga junto com o path 6;
                //      depois de FINAL_SPINUP_MS solta o block e liga intake e transmissão ----
                parallel(
                        follow(follower, path6()),
                        sequential(
                                shooterOn(),
                                waitMs(FINAL_SPINUP_MS),
                                blockReleased(),
                                intakeOn(),
                                transmiOn()
                        )
                )
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        mtIntake = hardwareMap.get(DcMotorEx.class, "mtIntake");
        mtTransmi = hardwareMap.get(DcMotorEx.class, "mtTransmi");
        mtIntake.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        mtTransmi.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        mtIntake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        mtIntake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        mtTransmi.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        mtTransmi.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        shooter = new Teste_ShooterSubsystem(hardwareMap, "mtShooter", "mtRolete");

        // Servos: só define a direção (invertidos, como no ServoConfig). Nenhuma posição é
        // comandada aqui, então eles ficam como estão até o primeiro comando da rotina.
        srvBlock = hardwareMap.get(Servo.class, "SRV BLOCK");
        srvFlowerLt = hardwareMap.get(Servo.class, "FLOWER LT");
        srvFlowerRt = hardwareMap.get(Servo.class, "FLOWER RT");
        //srvBlock.setDirection(ServoConfig.BLOCK_REVERSED ? Servo.Direction.REVERSE : Servo.Direction.FORWARD);
        srvFlowerLt.setDirection(ServoConfig.FLOWER_LT_REVERSED ? Servo.Direction.REVERSE : Servo.Direction.FORWARD);
        //srvFlowerRt.setDirection(ServoConfig.FLOWER_RT_REVERSED ? Servo.Direction.REVERSE : Servo.Direction.FORWARD);

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            shooter.update();        // o PIDF precisa rodar TODO loop
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            shooter.sendTelemetry(telemetry);
            telemetry.update();
        }

        // fim (ou STOP): desliga tudo
        shooter.stop();
        mtIntake.setPower(0);
        mtTransmi.setPower(0);
    }

    public Path path1() {
        return Paths.curve(start, path1Control1, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.line(path1, point2).constant(point2);
    }

    public Path path3() {
        return Paths.line(point2, point3).constant(point3);
    }

    public Path path4() {
        return Paths.line(point3, point4).constant(point4);
    }

    public Path path5() {
        return Paths.line(point5Start, point5).linear(point5Start, point5);
    }

    public Path path6() {
        return Paths.line(point6Start, point6).linear(point6Start, point6);
    }
}