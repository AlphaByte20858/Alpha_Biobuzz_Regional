package org.firstinspires.ftc.teamcode.pedroPathing;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {

    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("MEF");
        c.frontRightName.set("MDF");
        c.backLeftName.set("MET");
        c.backRightName.set("MDT");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
    });

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_SWINGARM_POD);
        c.xPodOffset.set(-5.597403218427043);
        c.yPodOffset.set(-5.326541690375862);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.4397617237352566);
                Controller secondaryTranslationalForward = Controller.proportional(0.1624802062705043);
                Controller primaryTranslationalLateral = Controller.proportional(2.1382767972548047);
                Controller secondaryTranslationalLateral = Controller.proportional(0.7900361407773426);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.02040437308954224));
                c.brake.set(Controller.proportionalFeedforward(0.017343717126110905));

                c.headingFeedback.set(Controller.proportional(7.796101291626521));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.05497565287168755, 0.00556707031531117));

                c.linearBrakeCoefficients.set(Matrix.diag(0.0579577580936375, 0.06825088858705072));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0024648353343945883, 0.0010883063661688334));

                c.maxAchievableForwardVelocity.set(53.042404743034034);
                c.maxAchievableStrafeVelocity.set(27.51066788631179);
                c.naturalForwardDeceleration.set(45.972050504344814);
                c.naturalStrafeDeceleration.set(87.12406866543287);
            }


    );
    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
}