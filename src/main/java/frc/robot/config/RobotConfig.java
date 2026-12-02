package frc.robot.config;

import frc.robot.Constants;

/** Valores de hardware que podem mudar entre chassis da equipe. */
public final class RobotConfig {
  private RobotConfig() {}

  public record DriveHardware(
      int leftLeaderCanId,
      int leftFollowerCanId,
      int rightLeaderCanId,
      int rightFollowerCanId,
      boolean leftInverted,
      boolean rightInverted,
      int encoderCountsPerRevolution) {}

  /**
   * CONFIGURACAO PROVISORIA copiada do repositorio EstruturaPadraoDeCodigo.
   * Confirme IDs CAN, inversoes e encoder com o hardware real antes do deploy.
   */
  public static DriveHardware getDriveHardware() {
    return switch (Constants.ROBOT_TYPE) {
      case COMPETITION -> new DriveHardware(1, 2, 3, 4, false, true, 4096);
    };
  }
}
