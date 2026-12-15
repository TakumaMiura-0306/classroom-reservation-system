package client_system;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Panel;
import java.awt.TextArea;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;

public class ReservationChoiceDialog extends Dialog implements ActionListener, WindowListener {

	ReservationControl	rc;						// Controlインスタンス
	String[]			target;					// 対象予約 {id,facility,day,start,end}
	String				resultMessage = "";		// 変更/削除の結果（ManageDialogが読む）

	TextArea	textTarget;						// 操作対象表示エリア
	Button		buttonUpdate;					// 変更
	Button		buttonDelete;					// 削除
	Button		buttonCancel;					// キャンセル

	Frame		parent;							// 変更ダイアログ生成用に親Frameを保持

	public ReservationChoiceDialog(Frame parent, ReservationControl rc, String[] target) {
		super(parent, "操作選択", true);			// モーダル
		this.parent = parent;
		this.rc = rc;
		this.target = target;

		// 操作対象表示エリア（固定メッセージ＋対象の予約内容を表示）
		// @5 利用日(yyyy-mm-dd)を「YYYY年MM月DD日」形式に変換（予約リストの表示形式と統一）
		String rday = target[2].substring(0, 4) + "年" + target[2].substring(5, 7) + "月" + target[2].substring(8, 10) + "日";
		textTarget = new TextArea("", 3, 40, TextArea.SCROLLBARS_NONE);	// @5 スクロールバー無しに変更
		textTarget.setEditable(false);
		textTarget.setText(
			"この予約に対して行う操作を選択してください。\n"
		  + "\n"
		  + rday + " " + target[3].substring(0, 5) + "～" + target[4].substring(0, 5) + " " + target[1] + "教室");

		// ボタン生成
		buttonUpdate = new Button("変更");
		buttonDelete = new Button("削除");
		buttonCancel = new Button("キャンセル");

		// パネル配置
		Panel panelCenter = new Panel();
		panelCenter.add(textTarget);
		Panel panelSouth = new Panel(new FlowLayout(FlowLayout.RIGHT));	// 仕様書3.5の図に合わせ右下寄せ
		panelSouth.add(buttonDelete);		// 仕様書3.5の図に合わせ「削除・変更・キャンセル」の順に配置
		panelSouth.add(buttonUpdate);
		panelSouth.add(buttonCancel);

		setLayout(new BorderLayout());
		add(panelCenter, BorderLayout.CENTER);
		add(panelSouth, BorderLayout.SOUTH);

		// リスナ登録
		buttonUpdate.addActionListener(this);
		buttonDelete.addActionListener(this);
		buttonCancel.addActionListener(this);
		addWindowListener(this);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == buttonUpdate) {
			resultMessage = rc.updateReservation(parent, target);
		} else if (e.getSource() == buttonDelete) {
			// @5 削除確認ダイアログを表示し，決定ボタン押下時のみ削除を実行する
			ReservationDeleteDialog rdd = new ReservationDeleteDialog(parent, target);
			rdd.setVisible(true);					// ここで制御がrddに移り，閉じるまで戻らない
			if (rdd.confirmed) {
				resultMessage = rc.deleteReservation(target);	// 決定：削除実行
			} else {
				resultMessage = "";					// キャンセル：削除せず予約リストへ戻る
			}
		} else if (e.getSource() == buttonCancel) {
			resultMessage = "";					// 何もせず戻る
		}
		setVisible(false);
		dispose();
	}

	// ==== WindowListener ====
	@Override public void windowClosing(WindowEvent e) { resultMessage = ""; setVisible(false); dispose(); }
	@Override public void windowOpened(WindowEvent e) {}
	@Override public void windowClosed(WindowEvent e) {}
	@Override public void windowIconified(WindowEvent e) {}
	@Override public void windowDeiconified(WindowEvent e) {}
	@Override public void windowActivated(WindowEvent e) {}
	@Override public void windowDeactivated(WindowEvent e) {}
}
