package frc.robot.auto;

import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.auto.NamedCommands;
import com.pathplanner.lib.config.ModuleConfig;
import com.pathplanner.lib.config.RobotConfig;
import com.pathplanner.lib.controllers.PPLTVController;
import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Constants;
import frc.robot.subsystems.drive.Drive;
import frc.robot.subsystems.drive.DriveConstants;
import org.littletonrobotics.junction.networktables.LoggedDashboardChooser;

/** Configuracao do PathPlanner e seletor de autonomos. */
public class Autos {
  private final LoggedDashboardChooser<Command> chooser;

  public Autos(Drive drive) {
    registerPendingIntakeCommands();
    configureAutoBuilder(drive);
    chooser = new LoggedDashboardChooser<>("Autonomo", AutoBuilder.buildAutoChooser());
  }

  public Command getSelected() {
    return chooser.get();
  }

  /**
   * O arquivo AutoTeste.auto referencia estes nomes, mas o projeto enviado ainda nao
   * possui subsistema de intake. Os comandos temporarios avisam e nao acionam hardware.
   * Substitua-os pelos comandos reais quando o IO do intake estiver definido.
   */
  private static void registerPendingIntakeCommands() {
    NamedCommands.registerCommand(
        "pegarPeca",
        Commands.runOnce(
            () ->
                DriverStation.reportWarning(
                    "PathPlanner: 'pegarPeca' ainda nao foi implementado (intake pendente).",
                    false)));
    NamedCommands.registerCommand(
        "largarPeca",
        Commands.runOnce(
            () ->
                DriverStation.reportWarning(
                    "PathPlanner: 'largarPeca' ainda nao foi implementado (intake pendente).",
                    false)));
  }

  private static void configureAutoBuilder(Drive drive) {
    ModuleConfig moduleConfig =
        new ModuleConfig(
            DriveConstants.WHEEL_RADIUS_METERS,
            DriveConstants.MAX_SPEED_METERS_PER_SECOND,
            DriveConstants.WHEEL_COEFFICIENT_OF_FRICTION,
            DCMotor.getCIM(1).withReduction(DriveConstants.GEAR_RATIO),
            DriveConstants.CURRENT_LIMIT_AMPS,
            DriveConstants.MOTORS_PER_SIDE);

    RobotConfig robotConfig =
        new RobotConfig(
            DriveConstants.ROBOT_MASS_KILOGRAMS,
            DriveConstants.MOMENT_OF_INERTIA_KILOGRAM_SQUARE_METERS,
            moduleConfig,
            DriveConstants.TRACK_WIDTH_METERS);

    AutoBuilder.configure(
        drive::getPose,
        drive::resetPose,
        drive::getRobotRelativeSpeeds,
        (speeds, feedforwards) -> drive.driveRobotRelative(speeds),
        new PPLTVController(Constants.LOOP_PERIOD_SECONDS),
        robotConfig,
        // Nao espelha: a configuracao atual nao declara o campo oficial da temporada.
        () -> false,
        drive);
  }
}
