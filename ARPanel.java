import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import java.io.*;
import java.util.*;
import javax.swing.*;
import javax.imageio.*;
import java.awt.geom.*;

/**
 * パネルクラス
 */
public class ARPanel extends JPanel {

	/** フェーズ */
	public static final int			PHASE_TITLE				= 0;
	public static final int			PHASE_GAMESTART			= 1;
	public static final int			PHASE_WARP				= 2;
	public static final int			PHASE_MUTEKI			= 3;
	public static final int			PHASE_GAME				= 4;
	public static final int			PHASE_CLEAR_ASTEROID	= 5;
	public static final int			PHASE_CLEAR_STAGE		= 6;
	public static final int			PHASE_NEXT_STAGE		= 7;
	public static final int			PHASE_CLASH				= 8;
	public static final int			PHASE_GAMEOVER			= 9;

	/** クリア */
	public static final int			CLEAR					= 5000;

	/** フォント */
	private final Font				FONT_TEXT				= new Font("ＭＳ ゴシック", Font.PLAIN, 16);
	private final Font				FONT_STAGE				= new Font("ＭＳ ゴシック", Font.PLAIN, 24);
	private final Font				FONT_STAGECLEAR			= new Font("ＭＳ ゴシック", Font.PLAIN, 24);
	private final Font				FONT_GAMEOVER			= new Font("ＭＳ ゴシック", Font.BOLD, 24);

	/** 倍率 */
	protected	float				scaleX					= 1.0f;
	protected	float				scaleY					= 1.0f;

	/** タイトル */
	private		ARTitle				title					= null;

	/** ワープ */
	private		ARWarp				warp					= null;

	/** クリア */
	private		ARShipClear			shipClear				= null;

	/** フェーズ */
	protected	int					phase					= 0;

	/** スコア */
	private		int					score					= 0;
	private		int					scoreHigh				= 30000;

	/** キーアダプター */
	private		MGKeyAdapter		mgka					= null;

	/** キーを押している状態一覧 */
	private		boolean[]			keyPressTbl				= null;

	/** ステージ */
	private		int					stage					= 0;

	/** 背景１位置 */
	private		int					yBackground1			= 0;
	/** 背景２位置 */
	private		int					yBackground2			= 0;

	/** 宇宙船位置 */
	protected	int					x						= 0;
	protected	int					y						= 0;

	/** 速度 */
	private		int					mx						= 0;
	private		int					my						= 0;

	/** 宇宙船の向き */
	private		int					muki					= 0;

	/** 小惑星位置 */
	private		int[]				xAsteroids				= new int[100];
	private		int[]				yAsteroids				= new int[100];

	/** 小惑星速度 */
	private		int[]				mxAsteroids				= new int[100];
	private		int[]				myAsteroids				= new int[100];

	/** 小惑星角度 */
	private		int[]				angleAsteroids			= new int[100];
	private		int[]				velocityAsteroids		= new int[100];

	/** 小惑星大きさ */
	private		int[]				widthAsteroids			= new int[100];

	/** 背景１ */
	private		BufferedImage		imageBackground1		= null;
	/** 背景２ */
	private		BufferedImage		imageBackground2		= null;

	/** 宇宙船 */
	protected	BufferedImage[]		imageShips				= null;

	/** 小惑星 */
	private		BufferedImage		imageAsteroid			= null;

	/** タイマー */
	private		java.util.Timer		timerThis				= null;

	/** 経過時間 */
	private		int					time					= 0;

	/** 時間（いろいろ） */
	private		int					timeWork				= 0;

	/** クリア時間 */
	protected	int					timeClear				= 0;

	/** 効果音 */
	private		KSoundWave			waveTitle				= null;
	private		KSoundWave			waveCredit				= null;
	private		KSoundWave[]		waveSpaces				= null;
	private		KSoundWave			waveGetReady			= null;
	private		KSoundWave			waveClash				= null;
	private		KSoundWave			waveGameOver			= null;
	private		KSoundWave			waveStageClear			= null;
	private		KSoundWave			waveStageStart			= null;
	private		KSoundWave			waveStageEnd			= null;

	/** ポジション（BGM） */
	private		int					posBgm					= 0;

	/** 時間（BGM） */
	private		int					timeBgm					= 0;
	private		int					timeBgmNext				= 0;

	/**
	 * コンストラクタ
	 */
	public ARPanel() {

		// スーパークラスを呼び出す
		super();

		try{

			// パネルサイズ
			super.setPreferredSize(new Dimension(800, 800));
			// レイアウト設定
			super.setLayout(null);

			// キー押下状況一覧を生成
			keyPressTbl = new boolean[256];

			// 背景１を読み込む
			InputStream isBackground1 = this.getClass().getResourceAsStream("imageBackground1.gif");
			imageBackground1 = ImageIO.read(isBackground1);
			isBackground1.close();

			// 背景２を読み込む
			InputStream isBackground2 = this.getClass().getResourceAsStream("imageBackground2.gif");
			imageBackground2 = ImageIO.read(isBackground2);
			isBackground2.close();

			// 宇宙船を読み込む
			imageShips = new BufferedImage[3];
			InputStream is0 = this.getClass().getResourceAsStream("imageShip0.gif");
			imageShips[0] = ImageIO.read(is0);
			is0.close();

			InputStream is1 = this.getClass().getResourceAsStream("imageShipR.gif");
			imageShips[1] = ImageIO.read(is1);
			is1.close();

			InputStream is2 = this.getClass().getResourceAsStream("imageShipL.gif");
			imageShips[2] = ImageIO.read(is2);
			is1.close();

			// 小惑星を読み込む
			InputStream isA = this.getClass().getResourceAsStream("imageAsteroid.gif");
			imageAsteroid = ImageIO.read(isA);
			isA.close();

			// キーアダプタを生成
			mgka = new MGKeyAdapter();
			// パネルにキーリスナーを追加する
			this.addKeyListener(mgka);

			// 効果音を生成
			waveTitle =  new KSoundWave(this, "sound/waveAsteroider.wav", true);
			waveCredit =  new KSoundWave(this, "sound/waveCredit.wav", false);
			waveSpaces = new KSoundWave[4];
			waveSpaces[0] = new KSoundWave(this, "sound/waveSpace0.wav", false);
			waveSpaces[1] = new KSoundWave(this, "sound/waveSpace1.wav", false);
			waveSpaces[2] = new KSoundWave(this, "sound/waveSpace2.wav", false);
			waveSpaces[3] = new KSoundWave(this, "sound/waveSpace3.wav", false);
			waveClash = new KSoundWave(this, "sound/waveClash.wav", false);
			waveStageClear = new KSoundWave(this, "sound/waveStageClear.wav", false);
			waveStageStart = new KSoundWave(this, "sound/waveStageStart.wav", false);
			waveStageEnd = new KSoundWave(this, "sound/waveStageEnd.wav", false);
			waveGameOver = new KSoundWave(this, "sound/waveGameOver.wav", false);

			// タイトルクラス生成
			title = new ARTitle(this);

			// ワープクラス生成
			warp = new ARWarp(this);

			// クリアクラス生成
			shipClear = new ARShipClear(this);

			// 初期化処理
			init();

			// タイマーを生成
			timerThis = new java.util.Timer();

			// タイマーをスタート
			timerThis.scheduleAtFixedRate(new TimerActionListener(), 1000l, 8l);

			// ゲームスタート
			start();

		}catch(Exception ex){
			ex.printStackTrace();
			JOptionPane.showMessageDialog(this, "ERROR : " + ex.toString());
		}

	} // end ARPanel

	/**
	 * 初期化処理
	 */
	public void init(){

		// タイトル初期化
		title.init();

		// ワープ初期化
		warp.init();

		// 時間
		time = -1;

		// ステージ
		stage = 1;

		// スコア
		score = 0;

		// 位置
		x = 384;
		y = -999;

		mx = 0;
		my = 0;

		// 時間（BGM）
		timeBgm = 0;
		// 次の時間（BGM）
		timeBgmNext = 0;

		// 小惑星を初期化
		for(int i = 0; i < 100; i++){
			yAsteroids[i] = -9999;
		}

	} // end init

	/**
	 * ゲームスタート
	 */
	public void start(){

		// タイトル
		phase = PHASE_TITLE;

	}

	/**
	 * タイトルBGMスタート
	 */
	public void startTitleBGM(){

		// 効果音をスタート
		waveTitle.start();

	}

	/**
	 * ワープ終了
	 */
	public void endWarp(){

		// 位置
		x = 384;
		y = 640;
		mx = 0;
		my = 0;

		// 時間
		timeWork = 0;

		// クリア時間
		timeClear = 0;

		// 無敵
		phase = PHASE_MUTEKI;

	}

	/**
	 * 実行
	 */
	public void run(){

		// 時間＋１
		time++;

		// 背景１移動タイミング
		if(time % 5 == 0){

			// 背景を進める
			yBackground1++;
			if(yBackground1 > 0){
				yBackground1 = -800;
			}

		} // end if 背景１移動タイミング

		// 背景２移動タイミング
		if(time % 2 == 0){

			// 背景を進める
			yBackground2 = yBackground2 + 1;
			if(yBackground2 > 0){
				yBackground2 = -800;
			}

		} // end if 背景１移動タイミング

		// 宇宙船移動タイミング
		if(time % 6 == 0){

			// 無敵中 or ゲーム中の場合、
			if(phase == PHASE_MUTEKI || phase == PHASE_GAME ||
							phase == PHASE_CLEAR_ASTEROID || phase == PHASE_CLEAR_STAGE){

				// 向きを初期化
				muki = 0;

				// 左の場合、
				if(isKeyCodePressed(KeyEvent.VK_LEFT)){
					// 左向きにする
					muki = 2;
					// 加速する
					mx = mx - 1;
				}

				// 右の場合、
				if(isKeyCodePressed(KeyEvent.VK_RIGHT)){
					// 左向きにする
					muki = 1;
					// 加速する
					mx = mx + 1;
				}

			} // end if ゲーム中の場合

		} // end if 宇宙船移動タイミング

		// 移動タイミング
		if(time % 2 == 0){

			// 無敵中、ゲーム中、クリア中の場合、
			if(phase == PHASE_MUTEKI || phase == PHASE_GAME ||
							phase == PHASE_CLEAR_ASTEROID || phase == PHASE_CLEAR_STAGE){

				// スコア＋10
				score = score + 10;

				// ハイスコアを超えた場合、
				if(score > scoreHigh){
					// ハイスコアを更新
					scoreHigh = score;
				}

				// 移動する
				x = x + mx;

				// 一番左に来た場合、
				if(x < 0){
					x = 0;
					mx = 0;

				// 一番右に来た場合、
				}else if(x > 800 - 32){
					x = 800 - 32;
					mx = 0;
				}

			// 激突している場合、
			}else if(phase == PHASE_CLASH){

				// 時間＋１
				timeWork++;

				// 位置移動
				x = x + mx;
				y = y + my;

				// ２秒経ったら
				if(timeWork == 120){

					// 時間を初期化
					timeWork = 0;

					// 効果音をスタート
					waveGameOver.start();

					// ゲームオーバー
					phase = PHASE_GAMEOVER;

				}

			// ゲームオーバー中の場合、
			}else if(phase == PHASE_GAMEOVER){

				// 時間＋１
				timeWork++;

				// ５秒経ったら
				if(timeWork == 300){

					// 初期化
					init();

					// ゲームスタート
					start();

				}

			} // ゲームオーバー中の場合

			// タイトル、クリア中、次のステージではない場合、
			if(phase != PHASE_TITLE && phase != PHASE_CLEAR_ASTEROID && phase != PHASE_CLEAR_STAGE && phase != PHASE_NEXT_STAGE){

				// パターン
				int pattern = (stage % 3 != 0)?stage % 3: 3;

				// 小惑星作る？
				if(pattern == 1 && Math.random() < (0.01 + stage * 0.003) ||
					pattern == 2 && Math.random() < (0.03 + stage * 0.004) ||
					pattern == 3 && Math.random() < (0.01 + stage * 0.002)){

					// 空いている小惑星を探す
					int pos = -1;
					for(int i = 0; i < 100; i++){
						if(yAsteroids[i] == -9999){
							pos = i;
							break;
						}
					}

					// 小惑星を初期化
					xAsteroids[pos] = (int)(Math.random() * 800) - 20;

					// パターン１
					if(pattern == 1){

						widthAsteroids[pos] = (int)(Math.random() * 150) + 30;
						yAsteroids[pos] = -widthAsteroids[pos];
						mxAsteroids[pos] = 2 + stage / 2 - (int)(Math.random() * (4 + stage));
						myAsteroids[pos] = 3 + (int)(stage / 1.5 + Math.random() * 4);
						angleAsteroids[pos] = (int)(Math.random() * 360);
						velocityAsteroids[pos] = (int)(Math.random() * 10);

					// パターン２
					}else if(pattern == 2){

						widthAsteroids[pos] = (int)(Math.random() * 30) + 30;
						yAsteroids[pos] = -widthAsteroids[pos];
						mxAsteroids[pos] = stage / 2 - (int)(Math.random() * (2 + stage));
						myAsteroids[pos] = 3 + (int)(stage / 1.5 + Math.random() * 4);
						angleAsteroids[pos] = (int)(Math.random() * 360);
						velocityAsteroids[pos] = (int)(Math.random() * 30);

					// パターン３
					}else{

						widthAsteroids[pos] = (int)(Math.random() * 100) + 100;
						yAsteroids[pos] = -widthAsteroids[pos];
						mxAsteroids[pos] = 3 + stage / 2 - (int)(Math.random() * (4 + stage));
						myAsteroids[pos] = 1 + (int)(stage / 1.5 + Math.random() * 4);
						angleAsteroids[pos] = (int)(Math.random() * 360);
						velocityAsteroids[pos] = (int)(Math.random() * 5);

					}

				} // end if 小惑星作る？

			} // end if 小惑星クリア中ではない場合

			// 小惑星一覧分、ループ
			for(int i = 0; i < 100; i++){

				// 小惑星が存在する？
				if(yAsteroids[i] != -9999){

					// 移動する
					xAsteroids[i] = xAsteroids[i] + mxAsteroids[i];
					yAsteroids[i] = yAsteroids[i] + myAsteroids[i];
					angleAsteroids[i] = angleAsteroids[i] + velocityAsteroids[i];

					// ゲーム中の場合、
					if(phase == PHASE_GAME){

						// 衝突判定
						if(xAsteroids[i] < x + 10 && x + 32 - 10 < xAsteroids[i] + widthAsteroids[i] &&
							yAsteroids[i] < y + 20 && y + 40 - 20 < yAsteroids[i] + widthAsteroids[i]){

							// 宇宙船を下げる
							mx = mxAsteroids[i];
							my = myAsteroids[i];

							// 効果音をスタート
							waveClash.start();

							// 時間を初期化
							timeWork = 0;

							// 激突
							phase = PHASE_CLASH;

						}

					} // end if ゲーム中の場合

					// 外に出たら
					if(yAsteroids[i] > 880){
						// 小惑星削除
						yAsteroids[i] = -9999;
					}

				} // 小惑星が存在する？

			} // end for 小惑星一覧分、ループ

			// 無敵中の場合、
			if(phase == PHASE_MUTEKI){

				// 時間＋１
				timeWork++;

				// ３秒経ったら
				if(timeWork > 180){
					// ゲーム中へ
					phase = PHASE_GAME;
				}

			}

			// 無敵中またはゲーム中の場合、
			if(phase == ARPanel.PHASE_MUTEKI || phase == PHASE_GAME){

				// クリア時間＋１
				timeClear++;

				// クリアになったら、
				if(timeClear > CLEAR){

					// 時間
					timeWork = 0;

					// 小惑星クリア
					phase = PHASE_CLEAR_ASTEROID;

				} // end if クリアになったら

			// 小惑星クリア中の場合、
			}else if(phase == PHASE_CLEAR_ASTEROID){

				// 時間＋１
				timeWork++;

				// ３秒経ったら
				if(timeWork > 180){

					// 時間
					timeWork = 0;

					// 効果音をスタート
					waveStageClear.start();

					// ステージクリア
					phase = PHASE_CLEAR_STAGE;

				}

			// ステージクリア中の場合、
			}if(phase == PHASE_CLEAR_STAGE){

				// 時間＋１
				timeWork++;

				// ４秒経ったら
				if(timeWork > 240){

					// 時間
					timeWork = 0;

					// 時間
					warp.init();

					// 効果音をスタート
					waveStageEnd.start();

					// 次のステージ
					phase = PHASE_NEXT_STAGE;

				}

			// 次のステージ中の場合、
			}if(phase == PHASE_NEXT_STAGE){

				// 時間＋１
				timeWork++;

				// ８秒経ったら
				if(timeWork > 480){

					// 時間
					timeWork = 0;

					// ステージ＋１
					stage++;

					// 時間
					warp.init();

					// 効果音をスタート
					waveStageStart.start();

					// ワープ
					phase = PHASE_WARP;

				}

			} // end if 次のステージ中の場合

		} // end if 移動タイミング

		// 描画タイミング
		if(time % 2 == 1){

			// 再描画
			repaint();

		}

		// タイトル以外の場合、
		if(phase != PHASE_TITLE){

			// 時間（BGM）＋１
			timeBgm++;

			// 効果音挿入タイミング
			if(timeBgm > timeBgmNext){

				// 効果音挿入タイミング
				waveSpaces[posBgm].start();

				// 時間（BGM）
				timeBgm = 0;
				// 次の時間（BGM）
				timeBgmNext = (int)(Math.random() * 840) + 420;
				// ポジション（BGM）
				posBgm = (posBgm + 1 + (int)(Math.random() * 3)) % 4;

			} // end if 効果音挿入タイミング

		} // end if タイトル以外の場合

		// タイトルの場合、
		if(phase == PHASE_TITLE){

			// スペースの場合、
			if(isKeyCodePressed(KeyEvent.VK_SPACE)){

				// 効果音をストップ
				waveTitle.stop();

				// 効果音をスタート
				waveCredit.start();

				// ワープ
				phase = PHASE_WARP;

			}

		} // end if タイトルの場合

	} // end run

	/**
	 * 描画メソッド
	 * <pre>
	 * ペイントする必要があるときにこのメソッドを呼び出されます。
	 * </pre>
	 */
	public void paint(Graphics g){

		// Graphics2Dを取得
		Graphics2D g2 = (Graphics2D) g;

		// Transformを取得する
		AffineTransform af = new AffineTransform();

		// スケールを設定する
		af.setToScale(this.scaleX, this.scaleY);

		// AffineTransformを設定する
		g2.setTransform(af);

		// 背景１を描画する
		g.drawImage(imageBackground1, 0, yBackground1, 800, 800, this);
		g.drawImage(imageBackground1, 0, yBackground1 + 800, 800, 800, this);

		// 背景２を描画する
		g.drawImage(imageBackground2, 0, yBackground2, 800, 800, this);
		g.drawImage(imageBackground2, 0, yBackground2 + 800, 800, 800, this);

		// タイトル描画
		title.paint(g);

		// ワープ描画
		warp.paint(g);

		// クリア描画
		shipClear.paint(g);

		// 小惑星一覧分、ループ
		for(int i = 0; i < 100; i++){

			// 小惑星が存在する？
			if(yAsteroids[i] != -9999){

				// 回転を計算
				double radAsteroid = angleAsteroids[i] * Math.PI/180;
				// 表示位置計算
				double xAsteroid = ((double)xAsteroids[i] + widthAsteroids[i] / 2) * scaleX;
				double yAsteroid = ((double)yAsteroids[i] + widthAsteroids[i] / 2) * scaleY;

				// 回転を加え、表示位置を決定する
				af.setToRotation(radAsteroid, xAsteroid, yAsteroid);

				// Transformを設定する
				g2.setTransform(af);

				// 小惑星を描画する
//				g2.drawImage(imageAsteroid, xAsteroids[i], yAsteroids[i], widthAsteroids[i], widthAsteroids[i], this);
				g2.drawImage(imageAsteroid, (int)(xAsteroids[i] * scaleX), (int)(yAsteroids[i] * scaleY),
											 (int)(widthAsteroids[i] * scaleX), (int)(widthAsteroids[i] * scaleX), this);

			} // 小惑星が存在する？

		} // end for 小惑星一覧分、ループ

		// 回転と表示位置を戻す
		af.setToRotation(0d, 0d, 0d);

		// スケールを設定する
		af.setToScale(this.scaleX, this.scaleY);

		// Transformを設定する
		g2.setTransform(af);

		// ゲーム中、クラッシュ、クリア中または無敵中で表示する場合
		if(phase == PHASE_GAME || phase == PHASE_CLASH ||
						phase == PHASE_CLEAR_ASTEROID || phase == PHASE_CLEAR_STAGE || 
						phase == PHASE_MUTEKI && time % 30 < 15){

			// 宇宙船を描画する
			g2.drawImage(imageShips[muki], x, y, 32, 40, this);

		}

		// 色の設定
		g2.setColor(Color.lightGray);

		// フォントの設定
		g2.setFont(FONT_TEXT);

		// タイトル以外
		if(phase != PHASE_TITLE){

			// ステージの表示
			g2.drawString("STAGE  " + stage, 100, 20);

			// スコアの表示
			g2.drawString("SCORE  " + score, 300, 20);

		}

		// ハイスコアの表示
		g2.drawString("HIGH-SCORE  " + scoreHigh, 500, 20);

		// ワープの場合、
		if(phase == PHASE_WARP){
			// フォントの設定
			g2.setFont(FONT_STAGE);
			// STAGE CLEARを表示
			g2.drawString("STAGE " + stage, 360, 350);

		// ステージクリアの場合、
		}else if(phase == PHASE_CLEAR_STAGE){
			// フォントの設定
			g2.setFont(FONT_STAGECLEAR);
			// STAGE CLEARを表示
			g2.drawString("STAGE CLEAR", 340, 350);

		// ゲームオーバーの場合、
		}else if(phase == PHASE_GAMEOVER){
			// フォントの設定
			g2.setFont(FONT_GAMEOVER);
			// GAME OVERを表示
			g2.drawString("ＧＡＭＥ　ＯＶＥＲ", 300, 350);
		}

	} // end paint

	/**
	 * キー押下中かをどうかをチェック
	 */
	public boolean isKeyCodePressed(int keyCode){

		return keyPressTbl[keyCode];

	} // end isKeyCodePressed

	/**
	 * キーアダプタークラス
	 */
	private class MGKeyAdapter extends KeyAdapter {

		/**
		 * キーを押したときに呼ばれます
		 */
		@Override
		public void keyPressed(KeyEvent ke){
			int code = ke.getKeyCode();
			if(code < 256){
				keyPressTbl[code] = true;
			}
		}

		/**
		 * キーを離したときに呼ばれます
		 */
		@Override
		public void keyReleased(KeyEvent ke){
			int code = ke.getKeyCode();
			if(code < 256){
				keyPressTbl[code] = false;
			}
		}

	} // MGKeyAsteroidsdapter

	/**
	 * タイマークラス
	 */
	private class TimerActionListener extends TimerTask {

		/**
		 * 実行
		 */
		@Override
		public void run(){

			// 実行メソッド呼び出し
			ARPanel.this.run();

		} // end actionPerformed

	} // end TimerActionListener

}
