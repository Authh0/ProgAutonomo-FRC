# Revisao tecnica — ProgAutonomo-FRC

## Problemas identificados no projeto enviado

1. O `RobotContainer` importava `frc.robot.subsystems.drive`, mas os arquivos estavam dentro
   de uma pasta `DriveSubsystem`, com diferenca de capitalizacao/nome em relacao ao pacote.
2. O `RobotContainer` chamava `Constants.getMode()`, mas `Constants` nao definia o modo,
   o periodo do loop nem a configuracao de simulacao/replay usada pelos outros arquivos.
3. `Drive.java`, `DriveIOSim.java` e `Autos.java` dependiam de classes/entradas que nao
   estavam implementadas ou nao eram geradas pelas dependencias do projeto.
4. `Autos.java` usava `LoggedDashboardChooser`, mas o AdvantageKit nao estava configurado
   como dependencia e faltava o annotation processor para gerar `DriveIOInputsAutoLogged`.
5. `Intake.java`, `IntakeCommands.java` e `IntakeConstants.java` estavam vazios; nao havia
   informacoes para criar uma implementacao real do mecanismo.
6. `AutoTeste.auto` referencia os comandos nomeados `pegarPeca` e `largarPeca`, mas esses
   comandos nao existiam no codigo original.
7. A implementacao de REVLib precisava ser atualizada para a API 2026: varias leituras do
   SPARK MAX e do encoder agora retornam `Signal<Double>`.

## O que foi alterado

- Padronizada a pasta do drivetrain para `subsystems/drive/` e mantidos os papeis IO,
  implementacao real, simulacao, subsistema, comandos e constantes.
- Criados `RobotConfig` e `RobotType`, mantendo o numero de equipe 9484 que estava no
  arquivo `.wpilib/wpilib_preferences.json` enviado.
- Incluidas as dependencias e o annotation processor do AdvantageKit 26.0.2, compativel
  com a linha WPILib 2026.2.1, alem da tarefa `replayWatch`.
- Migrada a classe principal para `LoggedRobot`, com inicializacao do logger no construtor.
- Habilitada a geracao de codigo de anotacoes no VS Code para a classe `DriveIOInputsAutoLogged`.
- Reconstruida a integracao PathPlanner com `AutoBuilder` e seletor AdvantageKit.
- Corrigida a leitura de `Signal<Double>` na implementacao SparkMax e o modo brake/coast
  para aplicar a todos os quatro controladores.
- Normalizada a saida arcade para nao exceder a tensao maxima ao combinar frente e giro.
- Mantidos sem alteracao os sete arquivos originais em `src/main/deploy/pathplanner/`. Eles ainda usam formato `2025.0` e nomes `Skystone`; precisam ser conferidos no PathPlanner GUI para garantir que correspondam ao campo/temporada atuais.
- Registrados avisos temporarios para `pegarPeca` e `largarPeca`; nao simulam nem acionam
  o intake. A implementacao real depende dos dados de hardware que nao vieram no ZIP.
- Removidos os arquivos de exemplo de WPILib que nao participavam da estrutura final.

## Validacoes e limitacoes

- Arquivos JSON de configuracao e dependencias foram verificados quanto a sintaxe.
- Os caminhos e arquivos de PathPlanner enviados foram preservados.
- A API de `Signal<T>` da REVLib 2026 foi conferida na documentacao: encoder, tensao,
  saida aplicada e corrente usam sinais, com `get(defaultValue)` para leitura valida.
- A compilacao Gradle nao pode ser confirmada neste ambiente: o wrapper precisou baixar
  Gradle 8.11 de `services.gradle.org`, mas a conexao foi bloqueada por falha de DNS.
  Portanto, esta entrega e uma revisao estatica; execute `./gradlew build` no VS Code/WPILib
  instalado e corrija qualquer erro de compilacao que apareca na sua maquina.
- Nenhum valor de CAN ID, inversao, motor, encoder, geometria ou ganho foi validado no robo.
  Nao faca deploy em hardware antes de conferir esses dados e testar o drivetrain suspenso.

## Fontes tecnicas consultadas

- Documentacao do AdvantageKit para projetos existentes e configuracao do `LoggedRobot`:
  https://docs.advantagekit.org/getting-started/installation/existing-projects/
- Lancamento AdvantageKit 26.0.2 para WPILib 2026.2.1:
  https://github.com/Mechanical-Advantage/AdvantageKit/releases/tag/v26.0.2
- API REVLib 2026 para `Signal<T>`, `SparkBase` e `RelativeEncoder`:
  https://codedocs.revrobotics.com/java/com/revrobotics/util/signal
  https://codedocs.revrobotics.com/java/com/revrobotics/spark/sparkbase
  https://codedocs.revrobotics.com/java/com/revrobotics/relativeencoder
- Documentacao PathPlanner para `NamedCommands` e `AutoBuilder`:
  https://pathplanner.dev/pplib-named-commands.html
  https://pathplanner.dev/api/java/com/pathplanner/lib/auto/AutoBuilder.html
