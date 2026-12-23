// Equinox Desktop update check: reads MeksWo/Equinox-Desktop GitHub Releases only.
// Never contacts upstream Limusic servers or trusts upstream signing keys.
import { toast } from './player.svelte';
import { t } from './i18n.svelte';
import { friendlyNetError } from './neterr';
import { openExternal, releaseNotes } from './api';
import { isNewer } from './version';
import { getVersion } from '@tauri-apps/api/app';

const RELEASES_URL = 'https://github.com/MeksWo/Equinox-Desktop/releases/latest';

/** How often the quiet check repeats while the app stays open. */
export const QUIET_INTERVAL_MS = 6 * 60 * 60 * 1000;

export const updateState = $state({
	available: null as { version: string; rollback: boolean } | null,
	canInstall: false,
	checking: false,
	installing: false
});

async function look(): Promise<boolean> {
	const current = await getVersion();
	const latest = (await releaseNotes()).find((r) => /^\d+\.\d+\.\d+/.test(r.version))?.version;
	if (!latest || latest === current || !isNewer(latest, current)) return false;
	updateState.canInstall = false;
	updateState.available = { version: latest, rollback: false };
	return true;
}

export function availableMessage(a: { version: string; rollback: boolean }): string {
	return t(a.rollback ? 'settings.about.rollback_available' : 'settings.about.update_available', {
		version: a.version
	});
}

export async function checkForUpdatesQuiet() {
	// Rolling alpha channel checks manually from Settings > About.
}

export async function recheckForUpdates() {
	updateState.available = null;
}

export async function checkForUpdatesInteractive(): Promise<{ message: string; error: boolean }> {
	updateState.checking = true;
	try {
		if (await look()) return { message: availableMessage(updateState.available!), error: false };
		return { message: t('settings.about.up_to_date'), error: false };
	} catch (e) {
		const detail = friendlyNetError(String(e), t('errors.unreachable'));
		return { message: t('settings.about.update_check_failed', { error: detail }), error: true };
	} finally {
		updateState.checking = false;
	}
}

export function openDownloadPage() {
	openExternal(RELEASES_URL).catch((e) => toast.error(t('toasts.browser_failed', { error: String(e) })));
}

export async function installUpdate() {
	openDownloadPage();
}
