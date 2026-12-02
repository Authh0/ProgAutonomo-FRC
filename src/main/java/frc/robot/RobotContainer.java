package frc.robot;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.auto.Autos;
import frc.robot.subsystems.drive.Drive;
import frc.robot.subsystems.drive.DriveCommands;
import frc.robot.subsystems.drive.DriveIO;
import frc.robot.subsystems.drive.DriveIOSim;
import frc.robot.subsystems.drive.DriveIOSparkMax;

/** Cria os subsistemas, seleciona IO e conecta os controles. */
public class RobotContainer {
  private final Drive drive;
  private final Autos autos;
  private final CommandXboxController driverController =
      new CommandXboxController(Constants.OperatorConstants.DRIVER_CONTROLLER_PORT);

  public RobotContainer() {
    DriveIO driveIO =
        switch (Constants.getMode()) {
          case REAL -> new DriveIOSparkMax();
          case SIM -> new DriveIOSim();
          // No replay, Logger.processInputs substitui as leituras pelo WPILOG.
          case REPLAY -> new DriveIO() {};
        };

    drive = new Drive(driveIO);
    autos = new Autos(drive);
    configureBindings();
  }

  private void configureBindings() {
    drive.setDefaultCommand(
        drive.arcadeDriveCommand(
            () -> -driverController.getLeftY(),
            () -> -driverController.getRightX()));

    driverController.a().onTrue(DriveCommands.nudgeForward(drive));
    driverController.b().whileTrue(drive.stopCommand());
  }

  public Command getAutonomousCommand() {
    return autos.getSelected();
  }
}
