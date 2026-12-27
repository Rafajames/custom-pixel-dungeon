package com.qsr.customspd.james;

import com.qsr.customspd.messages.Tr;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.qsr.customspd.ShatteredPixelDungeon;
import com.qsr.customspd.ui.RedButton;
import com.qsr.customspd.windows.WndMessage;
import com.watabou.utils.DeviceCompat;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Title screen button: checks the GitHub release and installs a newer APK.
 * On Android, the first check after the game opens downloads a newer build by itself
 * and opens the system install screen (one tap on Install; Android does not allow silent installs).
 */
public class UpdateButton extends RedButton {

	private static final String REPO = "Rafajames/custom-pixel-dungeon";
	private static final String API = "https://api.github.com/repos/" + REPO + "/releases/tags/latest";
	private static final String APK = "https://github.com/" + REPO + "/releases/download/latest/pixel-james.apk";

	private static final int CHECKING = 0, CURRENT = 1, AVAILABLE = 2, ERROR = 3, DOWNLOADING = 4;

	//only once per app launch, so backing out of the installer does not bring it back every visit to the title
	private static boolean autoTried = false;
	//build whose download was started in this launch (a new title screen keeps showing its progress)
	private static volatile int started = 0;

	private volatile int state = CHECKING;
	private volatile int remote = 0;
	//número que a pessoa vê (Version.NAME da versão nova)
	private volatile String remoteName = "";
	private String shown = "";
	//a pessoa tocou no botão: se der errado, um aviso explica (a busca sozinha, ao abrir o jogo, falha calada)
	private boolean asked = false;

	public UpdateButton() {
		super(Tr.t("Checking..."), 6);
		check();
	}

	private void check() {
		state = CHECKING;
		Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.GET);
		request.setUrl(API);
		request.setHeader("Accept", "application/vnd.github+json");
		request.setTimeOut(15000);
		Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
			@Override
			public void handleHttpResponse(Net.HttpResponse response) {
				String notes = response.getResultAsString();
				Matcher m = Pattern.compile("build=(\\d+)").matcher(notes);
				if (m.find()) {
					Matcher name = Pattern.compile("versao=(\\d+\\.\\d+)").matcher(notes);
					remoteName = name.find() ? name.group(1) : "#" + m.group(1);
					remote = Integer.parseInt(m.group(1));
					state = remote > ShatteredPixelDungeon.platform.buildNumber() ? AVAILABLE : CURRENT;
					if (state == AVAILABLE && started == remote && ShatteredPixelDungeon.platform.updateProgress() >= 0) {
						state = DOWNLOADING;
					} else if (state == AVAILABLE && !autoTried && DeviceCompat.isAndroid()) {
						autoTried = true;
						start();
					}
				} else {
					state = ERROR;
				}
			}

			@Override
			public void failed(Throwable t) {
				state = ERROR;
			}

			@Override
			public void cancelled() {
				state = ERROR;
			}
		});
	}

	@Override
	public void update() {
		super.update();
		String label;
		if (state == CHECKING) {
			label = Tr.t("Checking...");
		} else if (state == CURRENT) {
			label = Tr.t("Game up to date");
		} else if (state == AVAILABLE) {
			label = Tr.t("UPDATE ") + remoteName;
		} else if (state == ERROR) {
			label = Tr.t("Check for update");
			if (asked) {
				asked = false;
				ShatteredPixelDungeon.scene().addToFront(new WndMessage(remote > 0
						? Tr.t("The update could not be downloaded. Check your internet connection and tap the button again.")
						: Tr.t("Could not check for a new version. Check your internet connection and tap the button again.")));
			}
		} else {
			int p = ShatteredPixelDungeon.platform.updateProgress();
			if (p < 0) {
				state = ERROR;
				label = Tr.t("Check for update");
			} else if (p > 100) {
				label = Tr.t("Install again");
			} else {
				label = Tr.t("Downloading ") + p + "%";
			}
		}
		if (!label.equals(shown)) {
			shown = label;
			text(label);
		}
	}

	private void start() {
		state = DOWNLOADING;
		started = remote;
		ShatteredPixelDungeon.platform.downloadUpdate(APK, remote);
	}

	@Override
	protected void onClick() {
		int p = ShatteredPixelDungeon.platform.updateProgress();
		asked = true;
		if (state == AVAILABLE || (state == DOWNLOADING && (p > 100 || p < 0))) {
			start();
		} else if (state == CURRENT || state == ERROR) {
			check();
		} else if (state == DOWNLOADING) {
			ShatteredPixelDungeon.scene().addToFront(new WndMessage(Tr.t("Downloading. The install screen opens by itself.")));
		}
	}
}
