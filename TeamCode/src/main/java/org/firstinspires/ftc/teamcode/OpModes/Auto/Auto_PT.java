package org.firstinspires.ftc.teamcode.OpModes.Auto;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Testes.Teste_ShooterConfig;
import org.firstinspires.ftc.teamcode.Testes.Teste_ShooterSubsystem;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

@Autonomous(name = "Auto_ff", group = "Autonomous")
public class Auto_PT extends LinearOpMode {

    private Follower follower;
    private Teste_ShooterSubsystem shooter;
    private DcMotorEx mtIntake, mtTransmi;
    private Servo srvBlock, srvFlowerLt, srvFlowerRt;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(84.4029, 131.0793, -90);
    private final Pose path1 = poseFactory.of(129.6829, 47.1142, 0);
    private final Pose path1Control1 = poseFactory.of(125.266, 102.6129, 0);

    // Tempos (em milissegundos)
    private static final long STABILIZE_MS = 250;
    private static final long FEED_MS      = 3000;

    // Potências (mesmas do TeleOp)
    private static final double INTAKE_POWER  = -0.5;
    private static final double TRANSMI_POWER = -0.8;

    // Posições dos servos (ajustar após calibrar)
    private static final double FLOWER_UP_POS    = 0.7;
    private static final double BLOCK_CLOSED_POS = 0.7;
    private static final double BLOCK_OPEN_POS   = 0.3;

    private Command flowerUp() {
        return instant(() -> {
            srvFlowerLt.setPosition(FLOWER_UP_POS);
            srvFlowerRt.setPosition(FLOWER_UP_POS);
        });
    }

    private Command blockClose() { return instant(() -> srvBlock.setPosition(BLOCK_CLOSED_POS)); }
    private Command blockOpen()  { return instant(() -> srvBlock.setPosition(BLOCK_OPEN_POS)); }

    private Command shooterOn()  { return instant(() -> shooter.setEnabled(true)); }
    private Command shooterOff() { return instant(() -> shooter.setEnabled(false)); }

    private Command transmiOn()  { return instant(() -> mtTransmi.setPower(TRANSMI_POWER)); }
    private Command transmiOff() { return instant(() -> mtTransmi.setPower(0)); }
    private Command intakeOn()   { return instant(() -> mtIntake.setPower(INTAKE_POWER)); }
    private Command intakeOff()  { return instant(() -> mtIntake.setPower(0)); }

    public Command autoRoutine() {
        return sequential(
                shooterOn(),
                waitUntil(() -> shooter.isAtSpeed(Teste_ShooterConfig.AT_SPEED_TOLERANCE_RPM)),
                waitMs(STABILIZE_MS),
                transmiOn(),
                waitMs(FEED_MS),
                intakeOn(),
                waitMs(FEED_MS),
                intakeOff(),
                shooterOff(),
                follow(follower, path1())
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
        mtIntake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        mtTransmi.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        srvBlock = hardwareMap.get(Servo.class, "SRV BLOCK");
        srvFlowerLt = hardwareMap.get(Servo.class, "FLOWER LT");
        srvFlowerRt = hardwareMap.get(Servo.class, "FLOWER RT");

        shooter = new Teste_ShooterSubsystem(hardwareMap, "mtShooter", "mtRolete");

        blockClose();

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            shooter.update();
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

        shooter.stop();
        mtIntake.setPower(0);
        mtTransmi.setPower(0);
    }

    public Path path1() {
        return Paths.curve(start, path1Control1, path1).linear(start, path1);
    }
}