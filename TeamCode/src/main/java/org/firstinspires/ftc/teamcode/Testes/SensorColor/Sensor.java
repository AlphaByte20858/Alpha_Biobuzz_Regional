package org.firstinspires.ftc.teamcode.Testes.SensorColor;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;

public class Sensor extends OpMode {

    private CRServo servo; //definicao do servo
    private NormalizedColorSensor sensor;//definicao do sensor

    public void init(){
        servo = hardwareMap.get(CRServo.class,"servo");//iniializao do servo e do sensor
        sensor = hardwareMap.get(NormalizedColorSensor.class,"sensor");
    }

    public void loop(){

        NormalizedRGBA colors = sensor.getNormalizedColors();

    }
}
