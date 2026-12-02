package frc.robot.subsystems.drive;

/** Constantes fisicas, limites e ganhos do drivetrain (unidades SI). */
public final class DriveConstants {
  private DriveConstants() {}

  // Geometria (valores de partida; medir no chassi real).
  public static final double WHEEL_RADIUS_METERS = 0.0762;
  public static final double TRACK_WIDTH_METERS = 0.58;
  public static final double GEAR_RATIO = 10.71;
  public static final int MOTORS_PER_SIDE = 2;
  public static final double WHEEL_COEFFICIENT_OF_FRICTION = 1.2;
  public static final double METERS_PER_ENCODER_ROTATION =
      2.0 * Math.PI * WHEEL_RADIUS_METERS;

  // Limites.
  public static final double MAX_SPEED_METERS_PER_SECOND = 3.5;
  public static final int CURRENT_LIMIT_AMPS = 40;
  public static final double MAX_VOLTS = 12.0;

  // Feedforward inicial; precisa de caracterizacao SysId para uso preciso.
  public static final double FEEDFORWARD_KS_VOLTS = 0.15;
  public static final double FEEDFORWARD_KV_VOLTS_PER_METER_PER_SECOND = 2.60;
  public static final double VELOCITY_KP = 0.0;
  public static final double VELOCITY_KD = 0.0;

  // Comandos.
  public static final double SLOW_SPEED_METERS_PER_SECOND = 1.0;
  public static final double NUDGE_DISTANCE_METERS = 0.25;
  public static final double POSITION_TOLERANCE_METERS = 0.03;

  // Modelo de simulacao.
  public static final double ROBOT_MASS_KILOGRAMS = 60.0;
  public static final double MOMENT_OF_INERTIA_KILOGRAM_SQUARE_METERS = 7.5;
}
