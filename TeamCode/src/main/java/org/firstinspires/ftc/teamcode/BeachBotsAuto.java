package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Background.MecanumAutoDrive;
import org.firstinspires.ftc.teamcode.Background.RobotHardware;

@Autonomous(name = "BeachBots Auto Hybrid", group = "BeachBots")
public class BeachBotsAuto extends OpMode {

/////////////////////     HARDWARE     /////////////////////
    // RobotHardware owns all hardwareMap names, motor directions, and servo setup.
    private final RobotHardware robot = new RobotHardware();
    // Separate class handles all four mecanum drive motor encoder targets.
    private MecanumAutoDrive drive;

/////////////////////     VARIABLES     /////////////////////
    // These values survive between calls to loop().
    private static final double LAUNCH_TIME_SECONDS = 5; // Time spent launching.
    private static final double INTAKE_POWER = 0.5; // Feed balls once launcher is up to speed.



    private final ElapsedTime autoTimer = new ElapsedTime();

/////////////////////     AUTONOMOUS STATE MACHINE     /////////////////////


    // A state machine runs one step at a time without blocking loop().
    // START_DRIVE runs the drive command only ONCE; DRIVING checks its progress.
    private enum AutoState {
        LAUNCH,
        START_DRIVE, DRIVING,
        START_STRAFE, STRAFING,

        // START_ROTATE, ROTATING,
        COMPLETE,
        ERROR }


    private AutoState autoState = AutoState.LAUNCH;
    private MecanumAutoDrive.Result driveResult = MecanumAutoDrive.Result.RUNNING;

    @Override
//////////////////////// INITIALIZATION //////////////////////////////
    public void init() {
        robot.init(hardwareMap); // Map and configure all BeachBots hardware.
        drive = new MecanumAutoDrive(robot); // Reuse the four mapped drive motors.
        autoState = AutoState.LAUNCH;
        stopMechanisms(); // Do not spin launcher or feeders before START.

        telemetry.addLine("BeachBots Encoder Auto Ready");
        telemetry.addLine("Sequence: Launch, drive backward, stop");
        telemetry.update();
    }

    @Override
//////////////////////// RUNS ONCE WHEN PLAY IS PRESSED //////////////////////////////
    public void start() {
        autoTimer.reset(); // Begin timing the launcher sequence.
    }

    @Override
//////////////////////// AUTONOMOUS LOOP //////////////////////////////
    public void loop() {
        // Each pass through loop() executes the current state, then updates telemetry.
        switch (autoState) {

        //Launch 4 pollen into upwards facing cell
        //Place robot on back wall facing wall (Back to Hive)
        //DeSCRIBE HORIZONTAL PLACEMENT HERE
            case LAUNCH:
    ///////////////////// LAUNCHER CONTROLS /////////////////////
              //Starts Flywheel
                robot.launcher.setVelocity(RobotHardware.LAUNCHER_TARGET_VELOCITY);

                // Turns the windmill once the flywheel gets to the target velocity
                boolean launcherReady = robot.launcher.getVelocity()
                        >= RobotHardware.LAUNCHER_MIN_VELOCITY;
                robot.windmillServo.setDirection(CRServo.Direction.FORWARD);
                robot.windmillServo.setPower(launcherReady ? 1.0 : 0.0);
                robot.intake.setPower(launcherReady ? INTAKE_POWER : 0.0);


                //Times out after 10 seconds so if it's stuck it will go to the next line of code
                if (autoTimer.seconds() >= LAUNCH_TIME_SECONDS) {
                    stopMechanisms();
                    autoState = AutoState.START_STRAFE;
                }
                break;

            ///////////////////// BEGIN STRAFE /////////////////////
            case START_STRAFE:

                // Strafe right 12 inches at 40% power.
                // Maximum allowed time is 5 seconds.
                if (drive.strafeRight(37,0.5,3.0)) {
                    autoState = AutoState.STRAFING;
                } else {
                    autoState = AutoState.ERROR;
                }
                break;


            ///////////////////// MONITOR STRAFE /////////////////////
            case STRAFING:

                driveResult = drive.update();

                if (driveResult == MecanumAutoDrive.Result.SUCCESS) {
                    autoState = AutoState.START_DRIVE;

                } else if (driveResult != MecanumAutoDrive.Result.RUNNING) {
                    autoState = AutoState.ERROR;
                }
                break;


            case START_DRIVE:
    ///////////////////// BEGIN BACKWARD MOVEMENT /////////////////////
                // Drive the robot Backward @ 50% power for
                // Do not call it repeatedly in DRIVING or the targets would restart.
                if (drive.backward(74,0.25,10.0)) {
                    autoState = AutoState.DRIVING;
                } else {
                    autoState = AutoState.ERROR; // Reject invalid or overlapping commands.
                }
                break;

            case DRIVING:
            //Check the motors to make sure the drive code is stil running
    ///////////////////// CHECK MOTOR ENCODERS /////////////////////
                // update() checks all four wheels and the safety timeout.
                driveResult = drive.update();
                if (driveResult == MecanumAutoDrive.Result.SUCCESS) {
                    autoState = AutoState.COMPLETE;
                } else if (driveResult != MecanumAutoDrive.Result.RUNNING) {
                    autoState = AutoState.ERROR;
                }
                break;



            case COMPLETE:
                // Finished successfully. Motors were stopped by drive.update().
                break;

            case ERROR:
                // A drive timeout occurred. Leave motors stopped for safety.
                break;


                /*
    ///////////////////// BEGIN ROTATION /////////////////////
            case START_ROTATE:

                // Rotate left 90 degrees at 30% power.
                if (drive.rotateLeft(90, 0.3, 5.0)) {
                    autoState = AutoState.ROTATING;
                } else {
                    autoState = AutoState.ERROR;
                }
                break;


    ///////////////////// MONITOR ROTATION /////////////////////
            case ROTATING:

                driveResult = drive.update();

                if (driveResult == MecanumAutoDrive.Result.SUCCESS) {
                    autoState = AutoState.COMPLETE;

                } else if (driveResult != MecanumAutoDrive.Result.RUNNING) {
                    autoState = AutoState.ERROR;
                }
                break;

            case COMPLETE:
                // Finished successfully. Motors were stopped by drive.update().
                break;

            case ERROR:
                // A drive timeout occurred. Leave motors stopped for safety.
                break;

            */
        }



    //////////////////////// TELEMETRY /////////////////////////////////
        // Monitor progress and encoder positions on the Driver Station.
        telemetry.addData("Auto State", autoState);
        telemetry.addData("Elapsed Auto Time (s)", "%.1f", autoTimer.seconds());
        telemetry.addData("Launcher Velocity (ticks/s)", "%.0f", robot.launcher.getVelocity());

        telemetry.addData("Launcher Ready",
                robot.launcher.getVelocity() >=
                        RobotHardware.LAUNCHER_MIN_VELOCITY);

        telemetry.addData("Windmill Power",
                robot.windmillServo.getPower());

        telemetry.addData("Launcher Target",
                RobotHardware.LAUNCHER_TARGET_VELOCITY);

        telemetry.addData("Drive Result", driveResult);
        telemetry.addData("FL / FR Encoders", "%d / %d",
                robot.frontLeftDrive.getCurrentPosition(), robot.frontRightDrive.getCurrentPosition());
        telemetry.addData("BL / BR Encoders", "%d / %d",
                robot.backLeftDrive.getCurrentPosition(), robot.backRightDrive.getCurrentPosition());
        telemetry.addData("FL / FR Targets", "%d / %d", drive.getTarget(0), drive.getTarget(1));
        telemetry.addData("BL / BR Targets", "%d / %d", drive.getTarget(2), drive.getTarget(3));
        if (autoState == AutoState.ERROR) telemetry.addLine("WARNING: Drive failed or timed out!");
        if (autoState == AutoState.COMPLETE) telemetry.addLine("Auto Complete!");
        telemetry.update();
    } // Closes Autonomous Loop

//////////////////////// STOP WHEN OPMODE ENDS //////////////////////////////
        @Override
        public void stop() {
            if (drive != null) drive.stop();
            stopMechanisms();
        }

//////////////////////// HELPER FUNCTIONS //////////////////////////////
        private void stopMechanisms() {
            // Stop all launcher and intake motors/servos at the end of launching.
            robot.launcher.setVelocity(0);
            robot.intake.setPower(0);
            robot.windmillServo.setPower(0);
            robot.leftIntakeServo.setPower(0);
            robot.rightIntakeServo.setPower(0);
        }
    } // Closes BeachBotsAuto class
