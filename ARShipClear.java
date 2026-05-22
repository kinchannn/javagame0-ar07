import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.*;

/**
 * クリア宇宙船クラス
 */
public class ARShipClear {

	/** パネル */
	private		ARPanel			panel			= null;

	/** クリア宇宙船 */
	private		BufferedImage	imageShipClear	= null;

	/**
	 * コンストラクタ.
	 */
	public ARShipClear(ARPanel panel) throws IOException{

		// パネル
		this.panel = panel;

		// 宇宙船を読み込む
		InputStream is = this.getClass().getResourceAsStream("imageShipClear.gif");
		imageShipClear = ImageIO.read(is);
		is.close();

	} // end ARShipClear

	/**
	 * 描画
	 */
	public void paint(Graphics g){

		// 時間＋１
		int timeClear = panel.timeClear;

		// 無敵中、ゲーム中、クリア中の場合、
		if(panel.phase == ARPanel.PHASE_MUTEKI || panel.phase == ARPanel.PHASE_GAME ||
						panel.phase == ARPanel.PHASE_CLEAR_ASTEROID || panel.phase == ARPanel.PHASE_CLEAR_STAGE){

			// 宇宙船を描画する
			g.drawImage(imageShipClear, 800 * timeClear / ARPanel.CLEAR - 20, 6, 20, 16, panel);

		} // end if ゲーム中の場合

	} // paint

}
