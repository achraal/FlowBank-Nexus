<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Connexion — FlowBank-Nexus</title>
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

  <!-- Panneau gauche : Identité & infos sécurité (masqué sur mobile) -->
  <aside class="hidden lg:flex lg:w-[46%] bg-sidebar text-white flex-col justify-between p-12 border-r border-[#2A3140]">
    <!-- Brand -->
    <div class="flex items-center gap-3">
      <span class="inline-flex items-center justify-center w-10 h-10 rounded-lg bg-primary text-white text-lg">
        <i class="bi bi-bank2" aria-hidden="true"></i>
      </span>
      <div>
        <p class="text-lg font-semibold tracking-tight leading-none">FlowBank-Nexus</p>
        <p class="font-mono text-xs text-on-sidebar mt-1">BAM · Casablanca</p>
      </div>
    </div>

    <!-- Message central & infos clés -->
    <div class="max-w-md flex flex-col gap-6">
      <div>
        <span class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-white/10 text-on-sidebar font-mono text-xs mb-4">
          <i class="bi bi-shield-lock text-[#47CD89]" aria-hidden="true"></i>
          Authentification Keycloak OIDC
        </span>
        <h1 class="text-3xl font-semibold tracking-tight leading-tight">
          Votre espace bancaire distribué, sécurisé et en temps réel.
        </h1>
        <p class="text-sm text-on-sidebar mt-3 leading-relaxed">
          Accédez à vos comptes, suivez vos flux Kafka Streams en direct, téléchargez vos relevés PDF certifiés et échangez avec l'assistant IA.
        </p>
      </div>

      <!-- Points clés -->
      <div class="grid grid-cols-1 gap-3 pt-2">
        <div class="flex items-start gap-3 p-3.5 rounded-lg bg-white/5 border border-white/10">
          <i class="bi bi-activity text-[#8098F9] mt-0.5" aria-hidden="true"></i>
          <div>
            <p class="text-sm font-medium">Supervision temps réel</p>
            <p class="text-xs text-on-sidebar">Suivi instantané des crédits, débits et fenêtres glissantes de 5 min.</p>
          </div>
        </div>
        <div class="flex items-start gap-3 p-3.5 rounded-lg bg-white/5 border border-white/10">
          <i class="bi bi-key text-[#47CD89] mt-0.5" aria-hidden="true"></i>
          <div>
            <p class="text-sm font-medium">Sécurité OAuth2 / JWT</p>
            <p class="text-xs text-on-sidebar">Session protégée par Keycloak avec gestion fine des rôles (RBAC).</p>
          </div>
        </div>
        <div class="flex items-start gap-3 p-3.5 rounded-lg bg-white/5 border border-white/10">
          <i class="bi bi-stars text-[#B692F6] mt-0.5" aria-hidden="true"></i>
          <div>
            <p class="text-sm font-medium">Assistant IA intégré</p>
            <p class="text-xs text-on-sidebar">Interrogez vos opérations et synthèses en langage naturel.</p>
          </div>
        </div>
      </div>
    </div>

    <!-- Footer gauche -->
    <div class="flex items-center justify-between text-xs text-on-sidebar border-t border-white/10 pt-5">
      <span class="font-mono">TLS 1.3 · ISO 27001</span>
      <span>© 2026 FlowBank-Nexus</span>
    </div>
  </aside>

  <!-- Panneau droit : Formulaire de connexion Keycloak -->
  <main class="flex-1 flex flex-col justify-center items-center p-6 sm:p-10">
    <div class="w-full max-w-md flex flex-col gap-6">

      <!-- Logo mobile -->
      <div class="flex lg:hidden items-center justify-center gap-2.5 mb-2">
        <span class="inline-flex items-center justify-center w-9 h-9 rounded-lg bg-primary text-white">
          <i class="bi bi-bank2" aria-hidden="true"></i>
        </span>
        <span class="text-lg font-semibold text-text-main">FlowBank-Nexus</span>
      </div>

      <!-- Carte formulaire -->
      <div class="bg-surface border border-border rounded-xl p-8 shadow-sm">
        <div class="mb-6">
          <h2 class="text-2xl font-semibold text-text-main tracking-tight">Connexion</h2>
          <p class="text-sm text-text-muted mt-1">
            Identifiez-vous via votre compte Keycloak pour accéder au tableau de bord.
          </p>
        </div>

        <#if message?has_content && (message.type != 'warning' || !isAppInitiatedAction??)>
          <div role="alert" class="mb-5 rounded-lg bg-error-tint border border-error/20 px-4 py-3 flex items-start gap-2.5 text-sm text-error">
            <i class="bi bi-exclamation-triangle-fill mt-0.5" aria-hidden="true"></i>
            <span>${kcSanitize(message.summary)?no_esc}</span>
          </div>
        </#if>

        <form action="${url.loginAction}" method="post" class="flex flex-col gap-4">
          <!-- Identifiant / Email -->
          <div>
            <label for="username" class="block text-xs font-medium text-text-muted mb-1.5">
              Identifiant ou adresse email
            </label>
            <div class="relative">
              <i class="bi bi-person absolute left-3 top-1/2 -translate-y-1/2 text-text-muted" aria-hidden="true"></i>
              <input
                id="username"
                name="username"
                type="text"
                value="${(login.username!'')}"
                autocomplete="username"
                autofocus
                required
                placeholder="ex. karim.benali@casaflow.ma"
                class="w-full rounded-lg border border-[#858D9D] bg-surface pl-10 pr-3.5 py-2.5 text-sm text-text-main placeholder:text-text-muted/60 focus:border-primary focus:ring-2 focus:ring-primary/20 focus:outline-none"
              />
            </div>
          </div>

          <!-- Mot de passe -->
          <div>
            <div class="flex items-center justify-between mb-1.5">
              <label for="password" class="block text-xs font-medium text-text-muted">
                Mot de passe
              </label>
              <#if realm.resetPasswordAllowed>
                <a href="${url.loginResetCredentialsUrl}" class="text-xs font-medium text-primary hover:underline">
                  Mot de passe oublié ?
                </a>
              </#if>
            </div>
            <div class="relative">
              <i class="bi bi-lock absolute left-3 top-1/2 -translate-y-1/2 text-text-muted" aria-hidden="true"></i>
              <input
                id="password"
                name="password"
                type="password"
                autocomplete="current-password"
                required
                placeholder="••••••••••••"
                class="w-full rounded-lg border border-[#858D9D] bg-surface pl-10 pr-10 py-2.5 text-sm text-text-main placeholder:text-text-muted/60 focus:border-primary focus:ring-2 focus:ring-primary/20 focus:outline-none"
              />
              <button
                type="button"
                onclick="togglePassword()"
                aria-label="Afficher ou masquer le mot de passe"
                class="absolute right-3 top-1/2 -translate-y-1/2 text-text-muted hover:text-text-main"
              >
                <i id="eyeIcon" class="bi bi-eye" aria-hidden="true"></i>
              </button>
            </div>
          </div>

          <!-- Se souvenir de moi -->
          <div class="flex items-center justify-between pt-1">
            <#if realm.rememberMe>
              <label class="inline-flex items-center gap-2 text-xs text-text-muted cursor-pointer select-none">
                <input
                  id="rememberMe"
                  name="rememberMe"
                  type="checkbox"
                  class="rounded border-[#858D9D] text-primary focus:ring-primary/20"
                />
                <span>Se souvenir de moi</span>
              </label>
            <#else>
              <span></span>
            </#if>
            <span class="inline-flex items-center gap-1 text-xs text-success font-medium">
              <span class="w-1.5 h-1.5 rounded-full bg-success" aria-hidden="true"></span>
              SSO actif
            </span>
          </div>

          <!-- Bouton Connexion -->
          <button
            type="submit"
            name="login"
            class="mt-2 w-full inline-flex items-center justify-center gap-2 rounded-lg bg-primary text-white font-medium text-sm py-2.5 hover:bg-primary/90 focus:ring-4 focus:ring-primary/20 transition"
          >
            <span>Se connecter</span>
            <i class="bi bi-arrow-right" aria-hidden="true"></i>
          </button>
        </form>
      </div>

      <!-- Encart rappel sécurité -->
      <div class="rounded-lg bg-success-tint border border-success/20 px-4 py-3 flex items-start gap-2.5">
        <i class="bi bi-shield-check text-success mt-0.5 shrink-0" aria-hidden="true"></i>
        <p class="text-xs text-success leading-relaxed">
          <strong>Conseil sécurité :</strong> vérifiez que l'URL correspond bien à votre serveur Keycloak. Ne communiquez jamais vos identifiants ni vos codes de vérification.
        </p>
      </div>

      <!-- Infos techniques / support -->
      <p class="text-center text-xs text-text-muted">
        Besoin d'aide ? Contactez le support <span class="font-medium text-text-main">support@flowbank-nexus.ma</span>
      </p>
    </div>
  </main>

  <script>
    function togglePassword() {
      const input = document.getElementById('password');
      const icon = document.getElementById('eyeIcon');
      const isHidden = input.type === 'password';
      input.type = isHidden ? 'text' : 'password';
      icon.className = isHidden ? 'bi bi-eye-slash' : 'bi bi-eye';
    }
  </script>
</body>
</html>
