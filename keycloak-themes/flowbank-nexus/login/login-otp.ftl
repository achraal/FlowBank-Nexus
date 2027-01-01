<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Vérification OTP — FlowBank-Nexus</title>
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
<body class="min-h-screen bg-background text-text-main font-sans antialiased flex">

  <!-- Panneau gauche -->
  <aside class="hidden lg:flex lg:w-[46%] bg-sidebar text-white flex-col justify-between p-12 border-r border-[#2A3140]">
    <div class="flex items-center gap-3">
      <span class="inline-flex items-center justify-center w-10 h-10 rounded-lg bg-primary text-white text-lg">
        <i class="bi bi-bank2" aria-hidden="true"></i>
      </span>
      <div>
        <p class="text-lg font-semibold tracking-tight leading-none">FlowBank-Nexus</p>
        <p class="font-mono text-xs text-on-sidebar mt-1">BAM · Casablanca</p>
      </div>
    </div>

    <div class="max-w-md flex flex-col gap-5">
      <span class="inline-flex w-fit items-center gap-1.5 px-2.5 py-1 rounded-full bg-white/10 text-on-sidebar font-mono text-xs">
        <i class="bi bi-shield-check text-[#47CD89]" aria-hidden="true"></i>
        Double authentification (2FA)
      </span>
      <h1 class="text-3xl font-semibold tracking-tight leading-tight">
        Confirmez votre identité avec votre code unique.
      </h1>
      <p class="text-sm text-on-sidebar leading-relaxed">
        Ouvrez votre application d'authentification (Google Authenticator, FreeOTP ou Microsoft Authenticator) et saisissez le code à 6 chiffres affiché.
      </p>
    </div>

    <div class="flex items-center justify-between text-xs text-on-sidebar border-t border-white/10 pt-5">
      <span class="font-mono">TLS 1.3 · TOTP RFC 6238</span>
      <span>© 2026 FlowBank-Nexus</span>
    </div>
  </aside>

  <!-- Panneau droit -->
  <main class="flex-1 flex flex-col justify-center items-center p-6 sm:p-10">
    <div class="w-full max-w-md flex flex-col gap-6">

      <div class="bg-surface border border-border rounded-xl p-8 shadow-sm">
        <div class="mb-6">
          <div class="inline-flex items-center justify-center w-11 h-11 rounded-lg bg-primary/10 text-primary mb-4">
            <i class="bi bi-key-fill text-xl" aria-hidden="true"></i>
          </div>
          <h2 class="text-2xl font-semibold text-text-main tracking-tight">Code de vérification</h2>
          <p class="text-sm text-text-muted mt-1">
            Saisissez le code OTP à 6 chiffres généré par votre application.
          </p>
        </div>

        <#if message?has_content>
          <div role="alert" class="mb-5 rounded-lg bg-error-tint border border-error/20 px-4 py-3 flex items-start gap-2.5 text-sm text-error">
            <i class="bi bi-exclamation-triangle-fill mt-0.5 shrink-0" aria-hidden="true"></i>
            <span>${kcSanitize(message.summary)?no_esc}</span>
          </div>
        </#if>

        <form action="${url.loginAction}" method="post" class="flex flex-col gap-4">
          <#if otpLogin.userOtpCredentials?size gt 1>
            <div>
              <label for="selectedCredentialId" class="block text-xs font-medium text-text-muted mb-1.5">
                Appareil
              </label>
              <select
                id="selectedCredentialId"
                name="selectedCredentialId"
                class="w-full rounded-lg border border-[#858D9D] bg-surface px-3.5 py-2.5 text-sm text-text-main focus:border-primary focus:ring-2 focus:ring-primary/20 focus:outline-none"
              >
                <#list otpLogin.userOtpCredentials as otpCredential>
                  <option value="${otpCredential.id}" <#if otpCredential.id == otpLogin.selectedCredentialId>selected</#if>>
                    ${otpCredential.userLabel}
                  </option>
                </#list>
              </select>
            </div>
          </#if>

          <div>
            <label for="otp" class="block text-xs font-medium text-text-muted mb-1.5">
              Code à usage unique (6 chiffres)
            </label>
            <input
              id="otp"
              name="otp"
              type="text"
              inputmode="numeric"
              autocomplete="one-time-code"
              autofocus
              required
              maxlength="6"
              placeholder="000 000"
              class="w-full rounded-lg border border-[#858D9D] bg-surface px-4 py-3 text-center font-mono text-xl tracking-[0.4em] text-text-main placeholder:text-text-muted/40 focus:border-primary focus:ring-2 focus:ring-primary/20 focus:outline-none"
            />
          </div>

          <button
            type="submit"
            name="login"
            class="mt-2 w-full inline-flex items-center justify-center gap-2 rounded-lg bg-primary text-white font-medium text-sm py-2.5 hover:bg-primary/90 focus:ring-4 focus:ring-primary/20 transition"
          >
            <span>Vérifier et se connecter</span>
            <i class="bi bi-arrow-right" aria-hidden="true"></i>
          </button>
        </form>
      </div>

      <div class="rounded-lg bg-success-tint border border-success/20 px-4 py-3 flex items-start gap-2.5">
        <i class="bi bi-shield-check text-success mt-0.5 shrink-0" aria-hidden="true"></i>
        <p class="text-xs text-success leading-relaxed">
          Le code change toutes les 30 secondes. Ne le communiquez jamais par téléphone ou email.
        </p>
      </div>
    </div>
  </main>
</body>
</html>
