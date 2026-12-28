// Same colours as the Jz Platform Colours chat theme: [bar / glow, name].
const COLOURS = {
	TWITCH: ["145 70 255", "#c39bff"],
	KICK: ["83 252 24", "#93ff6b"],
	YOUTUBE: ["255 40 40", "#ff8a8a"],
	TIKTOK: ["255 80 175", "#ff9bd5"],
};

function paint(element, platform) {
	const [rgb, light] = COLOURS[platform] || ["139 124 255", "#b9b0ff"];
	element.style.setProperty("--c", rgb);
	element.style.setProperty("--light", light);
}

const UNITS = ["TIKTOK_COINS", "TWITCH_BITS", "KICK_KICKS"];
const number = (n, compact) => n.toLocaleString(undefined, compact && n >= 1e6 ? { notation: "compact", maximumFractionDigits: 1 } : { maximumFractionDigits: 2 });

const unit = (currency) => Widget.getSetting(`units.${currency.toLowerCase()}`) ?? "";

function money(amount, currency) {
	if (UNITS.includes(currency)) return `${number(amount)} ${unit(currency)}`.trim();
	try {
		// The browser in OBS may not be in Portuguese, and would write R$20.00.
		return amount.toLocaleString(currency === "BRL" ? "pt-BR" : undefined, { style: "currency", currency });
	} catch (e) {
		return number(amount); // Another platform's own currency.
	}
}

let loadedFont;
function setFont(font) {
	if (!font || font === loadedFont) return;
	loadedFont = font;
	const link = document.createElement("link");
	link.rel = "stylesheet";
	link.href = `https://fonts.googleapis.com/css?family=${encodeURIComponent(font)}:400,700&display=swap`;
	document.head.append(link);
	document.body.style.fontFamily = `"${font}", sans-serif`;
}

// The app's test events do not say which platform they stand for, so the pages make up their own gift from them.
const isTest = (event) => event.streamer.platform === "CASTERLABS_SYSTEM";
const isSelected = (platform) => (Widget.getSetting("platform.platforms") || []).includes(platform);

// The app adds these globals to the page shortly after it loads.
function whenReady(callback) {
	if (window.Koi && window.Widget && window.Widget.connectionId) callback();
	else setTimeout(() => whenReady(callback), 50);
}
