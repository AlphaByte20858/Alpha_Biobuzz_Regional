package org.firstinspires.ftc.teamcode.OpModes.Auto;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.*;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.Testes.Teste_ShooterConfig;
import org.firstinspires.ftc.teamcode.Testes.Teste_ShooterSubsystem;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

@Autonomous(name = "Auto_two", group = "Autonomous")
public class Auto_two extends LinearOpMode {

    private Follower follower;
    private Teste_ShooterSubsystem shooter;
    private DcMotorEx mtIntake, mtTransmi;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(59.4989, 132.7258, -90);
    private final Pose path1 = poseFactory.of(59.2931, 111.936, -90);
    private final Pose point2Start = poseFactory.of(59.2931, 111.936, 0);
    private final Pose point2 = poseFactory.of(9.4934, 96.7345, 0);
    private final Pose point2Control1 = poseFactory.of(5.1368, 82.7992, 0);

    // Tempos (em milissegundos)
    private static final long WAIT_START_MS    = 10000;
    private static final long FEED_TOGETHER_MS = 4000;

    // Potências (mesmas do TeleOp)
    private static final double INTAKE_POWER  = -0.5;
    private static final double TRANSMI_POWER = -0.8;
    private static final double FEED_TOGHETER = 4000;
    private static final double stabilize = 1000;

    private Command shooterOn()  { return instant(() -> shooter.setEnabled(true)); }
    private Command shooterOff() { return instant(() -> shooter.setEnabled(false)); }
    private Command transmiOn()  { return instant(() -> mtTransmi.setPower(TRANSMI_POWER)); }
    private Command transmiOff() { return instant(() -> mtTransmi.setPower(0)); }
    private Command intakeOn()   { return instant(() -> mtIntake.setPower(INTAKE_POWER)); }
    private Command intakeOff()  { return instant(() -> mtIntake.setPower(0)); }

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                waitMs(WAIT_START_MS),
                shooterOn(),
                waitUntil(() -> shooter.isAtSpeed(Teste_ShooterConfig.AT_SPEED_TOLERANCE_RPM)),
                waitMs(stabilize),
                parallel(
                        transmiOn(),
                        intakeOn()
                ),
                waitMs(FEED_TOGETHER_MS),
                parallel(
                        transmiOff(),
                        intakeOff()
                ),
                follow(follower, path1()),
                follow(follower, path2())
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

        shooter = new Teste_ShooterSubsystem(hardwareMap, "mtShooter", "mtRolete");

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
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.curve(point2Start, point2Control1, point2).linear(point2Start, point2);
    }
}