# ProgAutonomo-FRC — revisao estrutural

Projeto Java FRC 2026 reorganizado a partir do modelo de mecanismos do repositorio
`FRC-10466/EstruturaPadraoDeCodigo`. O drivetrain segue o contrato IO, com implementacao
fisica isolada, simulacao e logica independente do fabricante.

## Estrutura

```text
src/main/java/frc/
  lib/                         codigo reutilizavel entre temporadas
    math/ motors/ util/
  robot/                       codigo desta temporada
    auto/                      integracao PathPlanner
    commands/                  comandos que coordenam mecanismos
    config/                    configuracao por chassi (IDs/inversoes)
    subsystems/
      drive/                   mecanismo completo seguindo o molde IO
      intake/                  reservado; hardware ainda nao foi informado
    visualization/             telemetria/objetos de visualizacao
```

## Molde do drivetrain

- `DriveIO.java`: contrato e entradas registradas para replay.
- `DriveIOSparkMax.java`: implementacao fisica; unico arquivo do drivetrain que importa REVLib.
- `DriveIOSim.java`: simulacao fisica com `DifferentialDrivetrainSim`.
- `Drive.java`: odometria, logica de direcao e comandos simples.
- `DriveCommands.java`: comandos compostos do drivetrain.
- `DriveConstants.java`: geometria, limites e ganhos.

As leituras dos sensores passam por `DriveIOInputs`. A conversao do encoder para metros e
metros por segundo fica no IO, mantendo o restante do codigo em unidades SI.

## PathPlanner e AdvantageKit

O projeto mantem os arquivos de PathPlanner em `src/main/deploy/pathplanner/`. O seletor de
rotinas usa `LoggedDashboardChooser`. AdvantageKit foi adicionado ao Gradle e o `Robot`
inicializa o logger antes da criacao dos subsistemas. Os arquivos de auto/path enviados foram
preservados sem alteracoes; eles ainda usam o marcador de formato `2025.0` e nomes como
`Skystone`, entao confira no PathPlanner GUI se representam o campo e a temporada corretos.

O `AutoTeste.auto` enviado chama `pegarPeca` e `largarPeca`. Como o intake original estava
vazio e nao havia especificacao de motor, controlador ou sensor, esses dois nomes foram
registrados temporariamente como comandos de aviso: eles **nao acionam um mecanismo**. A
rotina pode percorrer os caminhos, mas ainda nao executa a coleta nem a liberacao de pecas.
Substitua os dois comandos em `auto/Autos.java` quando o subsistema de intake estiver pronto.

## Comandos

```bash
./gradlew build
./gradlew simulateJava
./gradlew deploy
./gradlew replayWatch
```

Para simular no computador, `Constants.DESKTOP_MODE` esta em `SIM`. Para reproduzir um
WPILOG, altere manualmente para `REPLAY` antes de iniciar o projeto.

## Antes de ligar no robo: conferir hardware

A configuracao em `config/RobotConfig.java` e provisoria e foi copiada do exemplo de
referencia: CAN IDs 1–4, dois CIM escovados por lado, SPARK MAX, encoder alternativo com
4096 counts/rev e inversoes esquerda/direita. Isso **nao confirma** que esse seja o hardware
do seu chassi. Verifique controlador, tipo de motor, IDs, encoder, fiação e inversoes com o
diagrama eletrico da equipe. O codigo configura `MotorType.kBrushed`; nao use no robo se os
motores/controladores instalados forem diferentes.

Tambem precisam ser medidos/calibrados no robo: raio da roda, largura entre rodas, reducao,
massa, momento de inercia, posicao do encoder, sinal do gyro e ganhos de feedforward. Os
valores atuais sao apenas valores iniciais herdados do exemplo. Em especial, confirme se o
encoder esta no eixo da roda ou no eixo do motor: se estiver no eixo do motor, a conversao
precisa considerar tambem a reducao.

A configuracao de PathPlanner tambem precisa de calibracao com o chassi real. O espelhamento
para a alianca vermelha esta desabilitado ate que a referencia de campo/alianca seja definida.
Nao trate a rotina autonoma como pronta para competicao sem testar odometria, sentidos dos
motores, escala das trajetorias, limites e comandos de mecanismo.
