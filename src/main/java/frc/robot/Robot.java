package frc.robot;

import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;

public class Robot extends TimedRobot {
  // 自律モードで走らせるCommandを保持。必要に応じてteleop開始時にキャンセルする。
  private Command m_autonomousCommand;

  // サブシステムやコマンドの束ね役。ボタン設定などもここに集約される。
  private final RobotContainer m_robotContainer;

  public Robot() {
    // RobotContainerを生成すると、スウェルブサブシステム・デフォルトコマンド・ボタンバインドが初期化される。
    m_robotContainer = new RobotContainer();
  }


  @Override
  public void robotPeriodic() {
    // CommandSchedulerは、ボタン入力の監視・Commandの実行管理・Subsytem#periodicの呼び出しを一手に担う中枢。
    CommandScheduler.getInstance().run();
  }

  @Override
  public void disabledInit() {}

  @Override
  public void disabledPeriodic() {}

  @Override
  public void autonomousPeriodic() {}

  @Override
  public void teleopInit() {

    // ドライバー操作に移ったら自律コマンドを終了させることで、手動操作と競合しないようにする。
    if (m_autonomousCommand != null) {
      m_autonomousCommand.cancel();
    }
  }

  @Override
  public void teleopPeriodic() {}

  @Override
  public void testInit() {
    // テストモード開始時に一旦全Commandを止め、テスト対象だけを安全に動かす。
    CommandScheduler.getInstance().cancelAll();
  }

  @Override
  public void testPeriodic() {}

  @Override
  public void simulationInit() {}

  @Override
  public void simulationPeriodic() {}
}
