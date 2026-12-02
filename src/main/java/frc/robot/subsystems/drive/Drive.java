package frc.robot.subsystems.drive;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.controller.SimpleMotorFeedforward;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.math.kinematics.DifferentialDriveKinematics;
import edu.wpi.first.math.kinematics.DifferentialDriveOdometry;
import edu.wpi.first.math.kinematics.DifferentialDriveWheelSpeeds;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import java.util.function.DoubleSupplier;
import org.littletonrobotics.junction.Logger;

/** Logica do drivetrain. Nao importa nenhuma classe de fabricante. */
public class Drive extends SubsystemBase {
  private final DriveIO io;
  private final DriveIOInputsAutoLogged inputs = new DriveIOInputsAutoLogged();

  private final SimpleMotorFeedforward feedforward =
      new SimpleMotorFeedforward(
          DriveConstants.FEEDFORWARD_KS_VOLTS,
          DriveConstants.FEEDFORWARD_KV_VOLTS_PER_METER_PER_SECOND);
  private final DifferentialDriveKinematics kinematics =
      new DifferentialDriveKinematics(DriveConstants.TRACK_WIDTH_METERS);
  private final DifferentialDriveOdometry odometry =
      new DifferentialDriveOdometry(new Rotation2d(), 0.0, 0.0);

  public Drive(DriveIO io) {
    this.io = io;
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs("Drive", inputs);
    odometry.update(getYaw(), inputs.leftPositionMeters, inputs.rightPositionMeters);
    Logger.recordOutput("Drive/Pose", getPose());
  }

  /** Arcade drive normalizado para que combinar frente + giro nao corte tensao. */
  public void driveArcade(double forwardPercent, double rotationPercent) {
    double forward = MathUtil.clamp(forwardPercent, -1.0, 1.0);
    double rotation = MathUtil.clamp(rotationPercent, -1.0, 1.0);
    double left = forward + rotation;
    double right = forward - rotation;
    double scale = Math.max(1.0, Math.max(Math.abs(left), Math.abs(right)));
    io.setVoltage(
        left / scale * DriveConstants.MAX_VOLTS,
        right / scale * DriveConstants.MAX_VOLTS);
  }

  /** Alimentacao por velocidade linear das rodas, em metros por segundo. */
  public void driveVelocity(double leftMetersPerSecond, double rightMetersPerSecond) {
    io.setVoltage(
        MathUtil.clamp(
            feedforward.calculate(leftMetersPerSecond),
            -DriveConstants.MAX_VOLTS,
            DriveConstants.MAX_VOLTS),
        MathUtil.clamp(
            feedforward.calculate(rightMetersPerSecond),
            -DriveConstants.MAX_VOLTS,
            DriveConstants.MAX_VOLTS));
  }

  /** Entrada robot-relative usada pelo PathPlanner. */
  public void driveRobotRelative(ChassisSpeeds speeds) {
    DifferentialDriveWheelSpeeds wheelSpeeds = kinematics.toWheelSpeeds(speeds);
    wheelSpeeds.desaturate(DriveConstants.MAX_SPEED_METERS_PER_SECOND);
    driveVelocity(wheelSpeeds.leftMetersPerSecond, wheelSpeeds.rightMetersPerSecond);
  }

  public void stop() {
    io.setVoltage(0.0, 0.0);
  }

  /** Zera os encoders sem alterar a pose estimada no campo. */
  public void resetEncoders() {
    Pose2d currentPose = getPose();
    io.resetEncoders();
    odometry.resetPosition(getYaw(), 0.0, 0.0, currentPose);
  }

  public void resetPose(Pose2d pose) {
    odometry.resetPosition(
        getYaw(), inputs.leftPositionMeters, inputs.rightPositionMeters, pose);
  }

  public void setBrakeMode(boolean enabled) {
    io.setBrakeMode(enabled);
  }

  public double getLeftPositionMeters() {
    return inputs.leftPositionMeters;
  }

  public double getRightPositionMeters() {
    return inputs.rightPositionMeters;
  }

  public double getAveragePositionMeters() {
    return (inputs.leftPositionMeters + inputs.rightPositionMeters) / 2.0;
  }

  public Rotation2d getYaw() {
    return new Rotation2d(inputs.gyroYawRadians);
  }

  public Pose2d getPose() {
    return odometry.getPoseMeters();
  }

  public ChassisSpeeds getRobotRelativeSpeeds() {
    return kinematics.toChassisSpeeds(
        new DifferentialDriveWheelSpeeds(
            inputs.leftVelocityMetersPerSecond,
            inputs.rightVelocityMetersPerSecond));
  }

  public Command arcadeDriveCommand(DoubleSupplier forward, DoubleSupplier rotation) {
    return run(() -> driveArcade(forward.getAsDouble(), rotation.getAsDouble()))
        .withName("ArcadeDrive");
  }

  /** Enquanto o botao estiver pressionado, mantem a tracao parada. */
  public Command stopCommand() {
    return run(this::stop).withName("StopDrive");
  }
}
