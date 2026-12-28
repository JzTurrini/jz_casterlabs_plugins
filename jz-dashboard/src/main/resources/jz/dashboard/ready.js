// Runs in the app's window when the plugin is ready. The app opens the Dashboard before it loads the
// plugins, and an area whose dock did not exist yet stays empty until the page is opened again.
(async () => {
	const ID = 'com.jz.dashboard';
	const onDashboard = () => location.pathname.endsWith('/dashboard');
	if (!onDashboard()) return; // It will open with the docks already there.

	// These started while the plugin was still loading, so the app refused them.
	for (const frame of document.querySelectorAll(`iframe[src*="${ID}"]`)) frame.src = frame.src;

	const { contents } = (await Caffeinated.UI.preferences).mainDashboard;
	const isEmpty = (area) => contents[area.dataset.position]?.startsWith(ID) && !area.querySelector('iframe');
	const hasEmpty = () => [...document.querySelectorAll('[data-position]')].some(isEmpty);

	if (!hasEmpty()) return;
	await new Promise((resolve) => setTimeout(resolve, 500)); // The page may still be filling its areas.
	if (onDashboard() && hasEmpty()) location.reload();
})();
