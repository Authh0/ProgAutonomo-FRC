package frc.robot.subsystems.drive;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.wpilibj.simulation.DifferentialDrivetrainSim;
import frc.robot.Constants;

/** Implementacao simulada do contrato do drivetrain. */
public class DriveIOSim implements DriveIO {
  private final DifferentialDrivetrainSim sim =
      new DifferentialDrivetrainSim(
          DCMotor.getCIM(DriveConstants.MOTORS_PER_SIDE),
          DriveConstants.GEAR_RATIO,
          DriveConstants.MOMENT_OF_INERTIA_KILOGRAM_SQUARE_METERS,
          DriveConstants.ROBOT_MASS_KILOGRAMS,
          DriveConstants.WHEEL_RADIUS_METERS,
          DriveConstants.TRACK_WIDTH_METERS,
          null);

  private double leftAppliedVolts = 0.0;
  private double rightAppliedVolts = 0.0;
  private double leftOffsetMeters = 0.0;
  private double rightOffsetMeters = 0.0;

  @Override
  public void updateInputs(DriveIOInputs inputs) {
    sim.update(Constants.LOOP_PERIOD_SECONDS);

    inputs.leftConnected = true;
    inputs.rightConnected = true;
    inputs.leftPositionMeters = sim.getLeftPositionMeters() - leftOffsetMeters;
    inputs.rightPositionMeters = sim.getRightPositionMeters() - rightOffsetMeters;
    inputs.leftVelocityMetersPerSecond = sim.getLeftVelocityMetersPerSecond();
    inputs.rightVelocityMetersPerSecond = sim.getRightVelocityMetersPerSecond();
    inputs.leftAppliedVolts = leftAppliedVolts;
    inputs.rightAppliedVolts = rightAppliedVolts;
    inputs.leftCurrentAmps = sim.getLeftCurrentDrawAmps();
    inputs.rightCurrentAmps = sim.getRightCurrentDrawAmps();
    inputs.gyroYawRadians = sim.getHeading().getRadians();
  }

  @Override
  public void setVoltage(double leftVolts, double rightVolts) {
    leftAppliedVolts =
        MathUtil.clamp(leftVolts, -DriveConstants.MAX_VOLTS, DriveConstants.MAX_VOLTS);
    rightAppliedVolts =
        MathUtil.clamp(rightVolts, -DriveConstants.MAX_VOLTS, DriveConstants.MAX_VOLTS);
    sim.setInputs(leftAppliedVolts, rightAppliedVolts);
  }

  @Override
  public void resetEncoders() {
    leftOffsetMeters = sim.getLeftPositionMeters();
    rightOffsetMeters = sim.getRightPositionMeters();
  }
}
