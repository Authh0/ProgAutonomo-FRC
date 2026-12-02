package frc.robot.subsystems.drive;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;

/** Comandos compostos que pertencem exclusivamente ao drivetrain. */
public final class DriveCommands {
  private DriveCommands() {}

  /** Move uma distancia assinada e sempre interrompe os motores ao terminar/cancelar. */
  public static Command driveDistance(Drive drive, double distanceMeters) {
    double targetMeters = Math.abs(distanceMeters);
    double direction = Math.signum(distanceMeters);

    if (targetMeters <= DriveConstants.POSITION_TOLERANCE_METERS) {
      return Commands.runOnce(drive::stop, drive).withName("DriveDistanceZero");
    }

    return Commands.sequence(
            Commands.runOnce(drive::resetEncoders, drive),
            Commands.run(
                    () ->
                        drive.driveVelocity(
                            direction * DriveConstants.SLOW_SPEED_METERS_PER_SECOND,
                            direction * DriveConstants.SLOW_SPEED_METERS_PER_SECOND),
                    drive)
                .until(
                    () ->
                        Math.abs(drive.getAveragePositionMeters())
                            >= targetMeters - DriveConstants.POSITION_TOLERANCE_METERS))
        .finallyDo(interrupted -> drive.stop())
        .withName("DriveDistance");
  }

  public static Command nudgeForward(Drive drive) {
    return driveDistance(drive, DriveConstants.NUDGE_DISTANCE_METERS)
        .withName("NudgeForward");
  }
}
