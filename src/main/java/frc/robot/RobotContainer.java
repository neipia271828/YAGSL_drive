// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import frc.robot.Constants.OperatorConstants;
import frc.robot.commands.ExampleCommand;
import frc.robot.subsystems.SwerveSubsystem;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.Trigger;

import swervelib.SwerveInputStream;
public class RobotContainer {
  // YAGSLで組み立てたスウェルブドライブをラップしたサブシステム。実際の走行制御はここが担当する。
  private final SwerveSubsystem drivebase = new SwerveSubsystem();

  // Xboxコントローラからドライバー入力を取得するCommandベースのラッパー。
  private final CommandXboxController m_driverController =
      new CommandXboxController(OperatorConstants.kDriverControllerPort);

  public RobotContainer() {
    configureBindings();
    // デフォルトコマンドとしてスワ―ブドライブを割り当て。
    // CommandSchedulerは他のコマンドがdrivebaseを占有しない限り、常にこのコマンドを実行し続ける。
    drivebase.setDefaultCommand(driveFieldOrentedAngularVelocity);
  }

  // スティック入力をYAGSLのSwerveInputStreamに流し込み、移動方向（X/Y）と回転速度を決定する。
  // ・左スティック：前後/左右の平行移動（値を反転して前進を正に揃える）
  // ・右スティックX：回転速度
  // ・deadbandとscaleで微小入力を殺しつつ最大速度を80%に制限
  // ・allianceRelativeControl(true)で自動的にアライアンスカラーに合わせて進行方向を反転させる
  SwerveInputStream driveAngularVelocity = SwerveInputStream.of(drivebase.getSwerveDrive(),
                                                                () -> m_driverController.getLeftY() * -1,
                                                                () -> m_driverController.getLeftX() * -1)
                                                                .withControllerRotationAxis(m_driverController::getRightX)
                                                                .deadband(OperatorConstants.DEADBAND)
                                                                .scaleTranslation(0.8)
                                                                .allianceRelativeControl(true);


  // 上記ストリームをコピーし、右スティックXYから「向き」（ヘディング）を指定できるモード。
  // headingWhile(true)により、右スティックを倒している間はその方向を保つよう自動旋回する。
  SwerveInputStream driveDriectAngle = driveAngularVelocity.copy().withControllerHeadingAxis(m_driverController::getRightX,
                                                                                             m_driverController::getRightY)
                                                                                           .headingWhile(true);

  // フィールド基準で指定角へ向かいつつ並進するコマンド。例：右スティックで常に前を向かせながら動かす。
  Command driveFieldorientedDriectAngle = drivebase.driveFieldOriented(driveDriectAngle);

  // 最も基本的な操作モード。左右スティックの値をそのままフィールド基準速度に変換して走行。
  Command driveFieldOrentedAngularVelocity = drivebase.driveFieldOriented(driveAngularVelocity);

  private void configureBindings() {
    // ここでボタン操作と個別のコマンドを結び付ける。現状は未使用なので、必要に応じて追加する。
  }
}
