<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Configurer l'OTP — FlowBank-Nexus</title>
  <script src="https://cdn.tailwindcss.com?plugins=forms"></script>
  <script>
    tailwind.config = {
      theme: {
        extend: {
          colors: {
            sidebar: '#0F1733',
            'on-sidebar': '#C7CDE0',
            primary: '#1D3FBF',
            background: '#F6F7F9',
            surface: '#FFFFFF',
            border: '#E4E7EC',
            'text-main': '#101828',
            'text-muted': '#475467',
            success: '#067647',
            'success-tint': '#ECFDF3',
            error: '#B42318',
            'error-tint': '#FEF3F2',
          },
          fontFamily: {
            sans: ['"Inter"', 'sans-serif'],
            mono: ['"IBM Plex Mono"', 'monospace'],
          },
        },
      },
    };
  </script>
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600&family=IBM+Plex+Mono:wght@500&display=swap" rel="stylesheet">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
</head>
<body class="min-h-screen bg-background text-text-main font-sans antialiased flex items-center justify-center p-6 sm:p-10">

  <main class="w-full max-w-lg bg-surface border border-border rounded-xl p-8 shadow-sm flex flex-col gap-6">
    <!-- En-tête -->
    <div class="flex items-center gap-3 pb-4 border-b border-border">
      <span class="inline-flex items-center justify-center w-10 h-10 rounded-lg bg-primary text-white text-lg">
        <i class="bi bi-qr-code-scan" aria-hidden="true"></i>
      </span>
      <div>
        <h1 class="text-xl font-semibold text-text-main tracking-tight">Configurer la double authentification</h1>
        <p class="text-xs text-text-muted">FlowBank-Nexus · Sécurité du compte</p>
      </div>
    </div>

    <#if message?has_content>
      <div role="alert" class="rounded-lg bg-error-tint border border-error/20 px-4 py-3 flex items-start gap-2.5 text-sm text-error">
        <i class="bi bi-exclamation-triangle-fill mt-0.5 shrink-0" aria-hidden="true"></i>
        <span>${kcSanitize(message.summary)?no_esc}</span>
      </div>
    </#if>

    <!-- Étapes + QR code -->
    <div class="flex flex-col gap-4">
      <p class="text-sm text-text-muted">
        1. Installez <strong>Google Authenticator</strong>, <strong>FreeOTP</strong> ou <strong>Microsoft Authenticator</strong> sur votre téléphone.<br>
        2. Scannez le QR code ci-dessous :
      </p>

      <div class="flex flex-col items-center justify-center p-4 rounded-xl bg-background border border-border">
        <img
          src="data:image/png;base64,${totp.totpSecretQrCode}"
          alt="QR code OTP"
          class="w-44 h-44 rounded-lg bg-white p-2 border border-border"
        />
        <p class="text-xs text-text-muted mt-3">Impossible de scanner ? Clé manuelle :</p>
        <code class="mt-1 px-3 py-1 rounded bg-white border border-border font-mono text-xs text-text-main select-all">
          ${totp.totpSecretEncoded}
        </code>
      </div>
    </div>

    <!-- Formulaire de validation -->
    <form action="${url.loginAction}" method="post" class="flex flex-col gap-4">
      <div>
        <label for="totp" class="block text-xs font-medium text-text-muted mb-1.5">
          3. Saisissez le code à 6 chiffres affiché par l'application
        </label>
        <input
          id="totp"
          name="totp"
          type="text"
          inputmode="numeric"
          autocomplete="one-time-code"
          autofocus
          required
          maxlength="6"
          placeholder="000 000"
          class="w-full rounded-lg border border-[#858D9D] bg-surface px-4 py-2.5 text-center font-mono text-xl tracking-[0.4em] text-text-main focus:border-primary focus:ring-2 focus:ring-primary/20 focus:outline-none"
        />
      </div>

      <div>
        <label for="userLabel" class="block text-xs font-medium text-text-muted mb-1.5">
          Nom de l'appareil (optionnel)
        </label>
        <input
          id="userLabel"
          name="userLabel"
          type="text"
          placeholder="ex. Mon iPhone"
          class="w-full rounded-lg border border-[#858D9D] bg-surface px-3.5 py-2.5 text-sm text-text-main focus:border-primary focus:ring-2 focus:ring-primary/20 focus:outline-none"
        />
      </div>

      <input type="hidden" id="totpSecret" name="totpSecret" value="${totp.totpSecret}" />

      <button
        type="submit"
        class="mt-1 w-full inline-flex items-center justify-center gap-2 rounded-lg bg-primary text-white font-medium text-sm py-2.5 hover:bg-primary/90 focus:ring-4 focus:ring-primary/20 transition"
      >
        <i class="bi bi-check-lg" aria-hidden="true"></i>
        <span>Activer l'OTP et continuer</span>
      </button>
    </form>
  </main>
</body>
</html>
