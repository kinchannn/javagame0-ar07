import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * フレームクラス
 */
public class ARFrame extends JFrame {

	private		ARPanel				panel		= null;

	/**
	 * ここからはじまります。
	 */
	public static void main(String[] args){
		ARFrame mg01 = new ARFrame();
	}

	/**
	 * コンストラクタ
	 */
	public ARFrame() {

		// スーパークラスを呼び出す
		super("ASTEROIDER");

		// ×ボタンが押されたら、終了する
		super.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		// レイアウト設定
		super.setLayout(new BorderLayout());

		// パネルを生成する
		panel = new ARPanel();

		// フレームのコンテントペインを置き換える
		super.setContentPane(panel);

		// フレームを表示
		super.setVisible(true);
		// サイズを最適化する
		super.pack();

		// フォーカスを当てる
		super.requestFocus();
		panel.requestFocus();

		// 拡大／縮小を行えるようにコンポーネントイベントを取得する
		super.addComponentListener(new RBFrameComponentAdapter());

	} // end ARFrame

	/**
	 * コンポーネントイベントアダプター
	 */
	private class RBFrameComponentAdapter extends ComponentAdapter {

		/**
		 * コンポーネントのサイズが変わると呼び出されます。
		 * <pre>
		 * 拡大／縮小の計算を行います。
		 * <pre>
		 */
		public void componentResized(ComponentEvent e){

			// パネルを取得
			ARPanel panel = ARFrame.this.panel;

			// サイズを取得する
			int width = panel.getWidth();
			int height = panel.getHeight();

			// パネルの最適な催場を取得
			Dimension d = panel.getPreferredSize();

			// 倍率を計算
			panel.scaleX = (float)(width / d.getWidth());
			panel.scaleY = (float)(height / d.getHeight());

		} // end componentResized

	} // end RBFrameComponentAdapter

}
