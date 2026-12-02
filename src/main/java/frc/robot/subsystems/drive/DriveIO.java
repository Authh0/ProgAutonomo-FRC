package frc.robot.subsystems.drive;

import org.littletonrobotics.junction.AutoLog;

/** Contrato entre a logica do drivetrain e qualquer implementacao de hardware. */
public interface DriveIO {
  @AutoLog
  class DriveIOInputs {
    public boolean leftConnected = false;
    public boolean rightConnected = false;

    public double leftPositionMeters = 0.0;
    public double rightPositionMeters = 0.0;
    public double leftVelocityMetersPerSecond = 0.0;
    public double rightVelocityMetersPerSecond = 0.0;

    public double leftAppliedVolts = 0.0;
    public double rightAppliedVolts = 0.0;
    public double leftCurrentAmps = 0.0;
    public double rightCurrentAmps = 0.0;
    public double gyroYawRadians = 0.0;
  }

  default void updateInputs(DriveIOInputs inputs) {}
  default void setVoltage(double leftVolts, double rightVolts) {}
  default void setBrakeMode(boolean enabled) {}
  default void resetEncoders() {}
}
