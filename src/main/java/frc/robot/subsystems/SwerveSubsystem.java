package frc.robot.subsystems;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import frc.robot.Constants;

import java.io.File;

import edu.wpi.first.wpilibj.Filesystem;
import swervelib.parser.SwerveParser;
import swervelib.SwerveDrive;
import swervelib.SwerveInputStream;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class SwerveSubsystem extends SubsystemBase {

  // deploy/swerve 配下にあるYAGSLの設定ファイルを指すディレクトリ
  private final File directory = new File(Filesystem.getDeployDirectory(), "swerve");
  // YAGSLが提供するスウェルブ駆動クラス。モジュールやオドメトリをまとめて面倒みてくれる。
  private final SwerveDrive swerveDrive;

  public SwerveSubsystem() {
    try {
      // 設定ファイルを読み込み、最大速度や初期Poseを指定してスウェルブドライブを生成する。
      swerveDrive = new SwerveParser(directory)
          .createSwerveDrive(Constants.maxSpeed,
              new Pose2d(0, 0, Rotation2d.fromDegrees(0)));
      // 必要ならここでジャイロをゼロ化して初期方位を合わせる。
      // swerveDrive.zeroGyro();
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public void periodic() {
    // 毎ループでオドメトリを更新し、フィールド上の位置を推定する。
    swerveDrive.updateOdometry();
  }

  // RobotContainer側からYAGSLの低レベル制御にアクセスするためのアクセサ。
  public SwerveDrive getSwerveDrive() { return swerveDrive; }

  // タンクドライブでいうところの左右速度指定に近く、直接ロボット座標系で速度を与える。
  public void driveFieldOriented(ChassisSpeeds vel) {
    swerveDrive.driveFieldOriented(vel);
  }

  // 入力ストリーム（ジョイスティックの値→ChassisSpeeds変換）を受け取り、
  // フィールド基準（ジャイロ補正済み）で走行させるCommandを生成する。
  // CommandSchedulerがこのCommandを常に走らせることで、ドライバー入力が連続反映される。
  public Command driveFieldOriented(SwerveInputStream inputStream) {
    return Commands.run(() -> swerveDrive.driveFieldOriented(inputStream.get()), this);
  }
}
