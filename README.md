MD ARSHAD DIGITAL TOOLS 2.0 — REDESIGNED BUILD

FILES
- index.html: redesigned app. Existing Supabase auth and original tool modules are retained.
- MD-Arshad-Digital-Tools-Additive-Management-SQL.sql: additive migration from your supplied source ZIP.

INSTALL
1. Keep a backup of your current GitHub Pages index.html.
2. Upload this index.html to the same repository path and commit.
3. Hard-refresh the published website (Ctrl+Shift+R).
4. Test login, each old tool, live previews, printing, WhatsApp share, stock and student records.

IMPORTANT
- Existing modules use your supplied Supabase project/configuration. Do not expose or change credentials.
- CRM, supplier, staff and catalogue-builder entries in this build are saved in the current browser only (localStorage). They are not cloud-synced and are not multi-user. Export local data backup in Workspace Settings.
- Reports summarize records available in the existing app's loaded caches. Verify field names and totals against your actual Supabase schema before using for accounting.
- Online Shop Builder is a catalogue preview/print tool only. It does not publish a public store, take orders or process payments.
- Payment gateway, subscriptions, public storefront hosting and secure role-based staff access are not connected.
- AI assistant and AI photo extraction still depend on the existing Supabase Edge Function named md-ai.
- No AdSense approval or payment settlement is guaranteed.

The original SQL migration is included unchanged and only creates the inventory_items and student_records tables described in the original README. Run it only if those tables are not already installed.
