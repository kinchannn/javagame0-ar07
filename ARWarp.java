import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.*;

/**
 * ワープクラス
 */
public class ARWarp {

	/** パネル */
	private		ARPanel			panel			= null;

	/** 時間 */
	private		int				timeWarp		= 0;

	/** 宇宙船 */
	private		BufferedImage	imageShip		= null;

	/** 星 */
	private		BufferedImage	imageWarpStar	= null;

	/** 星 */
	private		int[]			xs				= new int[140];
	private		int[]			ys				= new int[140];
	private		int[]			ss				= new int[140];
	private		int[]			ws				= new int[140];

	/**
	 * コンストラクタ.
	 */
	public ARWarp(ARPanel panel) throws IOException {

		// パネル
		this.panel = panel;

		// 宇宙船
		imageShip = panel.imageShips[0];

		// 星を読み込む
		InputStream isWarpStar = this.getClass().getResourceAsStream("imageWarpStar.gif");
		imageWarpStar = ImageIO.read(isWarpStar);
		isWarpStar.close();

	} // end ARWarp

	/**
	 * 初期化.
	 */
	public void init(){

		// 時間
		timeWarp = 0;

		// 星
		for(int i = 0; i < 140; i++){
			ys[i] = 800;
		}

	} // end init

	/**
	 * 描画
	 */
	public void paint(Graphics g){

		// ワープフェーズの場合、
		if(panel.phase == ARPanel.PHASE_WARP){

			// 時間＋１
			timeWarp++;

			//
			// 黄色い線
			//

			// 0.25秒
			if(timeWarp < 15){

				// 黄色
				g.setColor(Color.yellow);
				// 塗りつぶし
				g.fillRect(399, 800 - 800 * timeWarp / 30, 2, 800 * timeWarp / 30);

			// 1.0秒
			}else if(timeWarp < 60){

				// 黄色
				g.setColor(Color.yellow);
				// 塗りつぶし
				g.fillRect(399, 0, 2, 800);

			// 1.5秒
			}else if(timeWarp < 90){

				// 黄色
				g.setColor(Color.yellow);
				// 塗りつぶし
				g.fillRect(399 - 16 * (timeWarp - 60) / 30, 0, 32 * (timeWarp - 60) / 30 + 2, 800);

			// 2.5秒
			}else if(timeWarp < 150){

				// 黄色
				g.setColor(Color.yellow);
				// 塗りつぶし
				g.fillRect(384, 0, 32, 800);

			// 4.0秒
			}else if(timeWarp < 240){

				// 黄色から減色していく
				g.setColor(new Color(255 - 255 * (timeWarp - 150) / 90, 255 - 255 * (timeWarp - 150) / 90, 0));
				// 塗りつぶし
				g.fillRect(384, 0, 32, 800);

			}

			//
			// 宇宙船
			//

			// 2.0～4.0秒
			if(timeWarp > 120 && timeWarp < 240){

				// 等間隔の位置を計算
				int yy = 150 - (timeWarp - 120) * 150 / 120;

				// ループ
				for(int i = -7; i < 3; i++){

					// 点滅させる
					if((timeWarp + i) % 4 < 2){

						// 宇宙船を描画する
						g.drawImage(imageShip, 384, 640 + i * yy, 32, 40, panel);

					}

				} // end for ループ

			}

			// 4.0秒
			if(timeWarp == 240){

				// ワープ終了
				panel.endWarp();

			}

		// 次のステージの場合、
		}else if(panel.phase == ARPanel.PHASE_NEXT_STAGE){

			// 時間＋１
			timeWarp++;

			//
			// 星
			//

			// 星の数を計算
			int count = timeWarp / 3;
			count = (count <= 140)?count: 140;

			// 星が10個増えた場合、
			if(count % 10 == 0){

				// 星の数分、ループ
				for(int i = 0; i < count; i++){

					// 星のスピードをアップする
					ss[i]++;

				}

			} // end for 星が10個増えた場合

			// 星の数分、ループ
			for(int i = 0; i < count; i++){

				// 移動
				ys[i] = ys[i] + ss[i];

				// 7.0秒
				if(timeWarp < 420){

					// 星の表示が終わった場合、
					if(ys[i] >= 800){

						// 星を初期化
						xs[i] = (int)(Math.random() * 800);
						ys[i] = -1000;
						ss[i] = (timeWarp - 90) / 10 + 4;
						ws[i] = (int)(Math.random() * 4) + 2;

					} // end if 星の表示が終わった場合

				} // end if 7.0秒

				// 描画
				g.drawImage(imageWarpStar, xs[i], ys[i] , ws[i], 800, panel);

			} // end for 星の数分、ループ

			//
			// 黄色い線
			//

			// 0.25秒
			if(timeWarp < 15){

				// 黄色
				g.setColor(Color.yellow);
				// 塗りつぶし
				g.fillRect(panel.x + 15, 800 - 800 * timeWarp / 30, 2, 800 * timeWarp / 30);

			// 1.0秒
			}else if(timeWarp < 60){

				// 黄色
				g.setColor(Color.yellow);
				// 塗りつぶし
				g.fillRect(panel.x + 15, 0, 2, 800);

			// 1.5秒
			}else if(timeWarp < 90){

				// 黄色
				g.setColor(Color.yellow);
				// 塗りつぶし
				g.fillRect(panel.x + 16 - 16 * (timeWarp - 60) / 30, 0, 32 * (timeWarp - 60) / 30 + 2, 800);

			// 2.5秒
			}else if(timeWarp < 150){

				// 黄色
				g.setColor(Color.yellow);
				// 塗りつぶし
				g.fillRect(panel.x, 0, 32, 800);

			// 4.0秒
			}else if(timeWarp < 240){

				// 黄色から減色していく
				g.setColor(new Color(255 - 255 * (timeWarp - 150) / 90, 255 - 255 * (timeWarp - 150) / 90, 0));
				// 塗りつぶし
				g.fillRect(panel.x, 0, 32, 800);

			}

			//
			// 宇宙船
			//

			// 4.0秒～
			if(timeWarp > 240){

				// 何もしない

			// 2.0～4.0秒
			}else if(timeWarp > 120){

				// 等間隔の位置を計算
				int yy = (timeWarp - 120) * 150 / 120;

				// ループ
				for(int i = -7; i < 3; i++){

					// 点滅させる
					if((timeWarp + i) % 4 < 2){

						// 宇宙船を描画する
						g.drawImage(imageShip, panel.x, 640 + i * yy, 32, 40, panel);

					}

				}

			// ～2.0秒
			}else{
				// 宇宙船を描画する
				g.drawImage(imageShip, panel.x, 640, 32, 40, panel);
			}

		} // end if 次のステージの場合

	} // paint

}
