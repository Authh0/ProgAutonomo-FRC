package frc.robot;

import edu.wpi.first.wpilibj.RobotBase;
import frc.robot.config.RobotType;

/** Constantes que se aplicam ao robo inteiro. */
public final class Constants {
  private Constants() {}

  /** Tipo do chassi configurado em config/RobotConfig.java. */
  public static final RobotType ROBOT_TYPE = RobotType.COMPETITION;

  /** Periodo do loop principal do WPILib, em segundos. */
  public static final double LOOP_PERIOD_SECONDS = 0.02;

  /** Lido do wpilib_preferences.json que veio no projeto enviado. */
  public static final int TEAM_NUMBER = 9484;

  public static final class OperatorConstants {
    private OperatorConstants() {}
    public static final int DRIVER_CONTROLLER_PORT = 0;
  }

  public enum Mode {
    REAL,
    SIM,
    REPLAY
  }

  /** Mantenha SIM para simulacao fisica. Troque para REPLAY ao reproduzir um WPILOG. */
  private static final Mode DESKTOP_MODE = Mode.SIM;

  public static Mode getMode() {
    return RobotBase.isReal() ? Mode.REAL : DESKTOP_MODE;
  }
}
