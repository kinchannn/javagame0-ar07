import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.*;

/**
 * タイトルクラス
 */
public class ARTitle {

	/** 薄い黄色 */
	private final Color			COLOR_LIGHT_YELLOR	= new Color(128, 128, 0);

	/** フォント */
	private final Font			FONT_PUSH_SPACE_KEY	= new Font("ＭＳ ゴシック", Font.BOLD, 24);
	private final Font			FONT_TEXT			= new Font("ＭＳ ゴシック", Font.PLAIN, 16);

	/** パネル */
	private		ARPanel			panel				= null;

	/** 時間 */
	private		int				timeTitle			= 0;

	/** 時間線 */
	private		int				timeLine			= 0;

	/** タイトル */
	private		BufferedImage	imageAsteroider1	= null;
	private		BufferedImage	imageAsteroider2	= null;

	/** 幅高さ */
	private		int				width1				= 0;
	private		int				height1				= 0;
	private		int				width2				= 0;
	private		int				height2				= 0;

	/**
	 * コンストラクタ.
	 */
	public ARTitle(ARPanel panel) throws IOException {

		// パネル
		this.panel = panel;

		// タイトルを読み込む
		InputStream isAsteroider1 = this.getClass().getResourceAsStream("ASTEROIDER1.gif");
		imageAsteroider1 = ImageIO.read(isAsteroider1);
		isAsteroider1.close();

		InputStream isAsteroider2 = this.getClass().getResourceAsStream("ASTEROIDER2.gif");
		imageAsteroider2 = ImageIO.read(isAsteroider2);
		isAsteroider2.close();

		// 幅、高さを取得
		width1 = imageAsteroider1.getWidth();
		height1 = imageAsteroider1.getHeight();
		width2 = imageAsteroider2.getWidth();
		height2 = imageAsteroider2.getHeight();

	} // end ARTitle

	/**
	 * 初期化.
	 */
	public void init(){

		// 時間
		timeTitle = -1;

		// 時間線
		timeLine = -1;

	} // end init

	/**
	 * 描画
	 */
	public void paint(Graphics g){

		// タイトル中の場合、
		if(this.panel.phase == ARPanel.PHASE_TITLE){

			// 時間＋１
			timeTitle++;

			// 時間線＋１
			timeLine++;

			//
			// 線１
			//

			// 0.5秒
			if(timeLine < 30){

				// 黄色
				g.setColor(Color.yellow);

				// 塗りつぶし
				g.fillRect((timeLine - 15) * 50 + 50, 250, 700, 4);

			}

			//
			// 線２
			//

			// 0.5秒
			if(timeLine < 30){

				// なにもしない

			// 1.0秒
			}else if(timeLine < 60){

				// 薄い黄色
				g.setColor(COLOR_LIGHT_YELLOR);

				// 塗りつぶし
				g.fillRect((timeLine - 45) * 50 + 40, 254, 700, 3);

			}

			// 4.0秒
			if(timeLine >= 240){

				// 時間線を戻す
				timeLine = -1;

			}

			//
			// タイトル
			//

			// 1.5秒
			if(timeTitle < 90){

				// なにもしない

			// 2.5秒
			}else if(timeTitle < 150){

				// 描画
				g.drawImage(imageAsteroider1, 50, 250 - 100 * (timeTitle - 90) / 60, 750, 250,
								0, 0, width1, height1 * (timeTitle - 90) / 60, panel);
				g.drawImage(imageAsteroider2, 50, 250 , 750, 250 + 100 * (timeTitle - 90) / 60,
								0, height2 - height2 * (timeTitle - 90) / 60, width2, height2, panel);

			// 2.5秒～
			}else{

				// 描画
				g.drawImage(imageAsteroider1, 50, 150 , 750, 250, 0, 0, width1, height1, panel);
				g.drawImage(imageAsteroider2, 50, 250 , 750, 350, 0, 0, width2, height2, panel);

			}

			//
			// PUSH SPACE KEY / PROGRAMED BY KIN / MUSIC BY Aki2
			//

			// ～3.0秒
			if(timeTitle < 180){

				// なにもしない

			// 3.0秒～
			}else{

				// 灰色
				g.setColor(Color.gray);

				// フォントの設定
				g.setFont(FONT_PUSH_SPACE_KEY);

				// 描画
				g.drawString("PUSH SPACE KEY", 300, 450);

				// フォントの設定
				g.setFont(FONT_TEXT);

				// 描画
				g.drawString("PROGRAMED BY KIN  /  MUSIC BY Aki2", 250, 650);

			}

			//
			// タイトルBGMスタート
			//

			// 3.0秒
			if(timeTitle == 180){

				// タイトルBGMスタート
				panel.startTitleBGM();

			}

		} // end if タイトル中の場合

	} // paint

}
