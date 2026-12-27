import { Routes } from '@angular/router';
import { Accounts } from './accounts/accounts';
import { BotUi } from './bot-ui/bot-ui';
import { CreditsAdmin } from './credits-admin/credits-admin';
import { Customers } from './customers/customers';
import { roleGuard } from './guards/role.guard';
import { MyCredits } from './my-credits/my-credits';
import { MyProfile } from './my-profile/my-profile';
import { AnalyticsDashboard } from './analytics-dashboard/analytics-dashboard';
import {Notifications} from './notifications/notifications';
import {Statements} from './statements/statements';

export const routes: Routes = [
  {path: 'statements', component: Statements, canActivate: [roleGuard(['CLIENT', 'CONSEILLER'])]},
  { path: 'notifications', component: Notifications, canActivate: [roleGuard('CLIENT')] },
  { path: 'analytics', component: AnalyticsDashboard, canActivate: [roleGuard('CONSEILLER')] },
  { path: 'profile', component: MyProfile, canActivate: [roleGuard('CLIENT')] },
  { path: 'my-credits', component: MyCredits, canActivate: [roleGuard('CLIENT')] },
  { path: 'credits-admin', component: CreditsAdmin, canActivate: [roleGuard('CONSEILLER')] },
  { path: 'customers', component: Customers, canActivate: [roleGuard('CONSEILLER')] },
  { path: 'accounts', component: Accounts, canActivate: [roleGuard('CONSEILLER')] },
  { path: 'bot', component: BotUi },
  { path: '', redirectTo: 'my-credits', pathMatch: 'full' },
];
