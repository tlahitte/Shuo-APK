# Shuo 1.0.0 · Google Play submission guide

**Upload Shuo-1.0.0-play.aab** in [Play Console](https://play.google.com/console/).
Package `com.shuo.travel` · version code 5 · Android 8.0+ · targets Android 16 (API 36).
The bundle is signed locally. Google has not reviewed or published it.

## 1. Set up the app

Complete developer and device verification if requested. Create an app with French as
the default language. Suggested settings are **Free**, **App**, **Travel & Local**.
Decide pricing before publishing. A free app cannot later become a paid download
under the same package. Supply a monitored public support email, select countries
and confirm rights to distribute the phrase list, branding and artwork.

## 2. Keep existing installations updatable

Do this before distributing the first test build. Google Play usually generates a
new signing key. Existing Shuo users need the original signing identity for an
in-place upgrade.

1. On the first release, open **Play app signing** and choose **Change key** or
   **Provide a copy of your app signing key**. Follow the [current Console instructions](https://support.google.com/googleplay/android-developer/answer/9842756?hl=en).
2. Use Google's PEPK tool and the encryption parameters from this app's Console
   to transfer the **original release signing key** from `shuo-release.p12`.
   Submit only the encrypted export through the official flow. Never share a
   keystore or environment file. Verify the original signing certificate below.
3. The AAB uses a separate **upload key**. Register its public certificate
   `upload-cert.pem` if requested. Both keystores and their credentials live
   outside the repository in the sibling `Shuo-APK-signing` folder. Keep secure
   backups of both sets.
4. Verify the signing certificates in Play Console and test an upgrade using an
   internal testing link on a device with the signed GitHub 0.3.0 app installed.
   Export any personal cards first. If the signing identity differs, stop before rollout.

| Certificate | SHA-256 |
| --- | --- |
| Original app signing | `d77d68c5286e4e112737bb943d3296c6f1097db0fe078a7ad34ace6e065ed2fd` |
| Play upload | `ca130db0968c7da36d68878bf6fee8105a9a99cbf995cd8b6cb9714de84232e3` |

The universal Play APK (code 5) is for local testing. Use a clean test device or an
older release for Play track testing. Play will not offer code 5 as an upgrade to
code 5. The optional local `github` build (code 4) retains a self-updater. Keep it out of Play.

## 3. Publish the privacy policy and complete App content

The [public privacy policy](https://tlahitte.github.io/Shuo-APK/privacy/) is hosted on the
`gh-pages` branch. The four HTML pages live in `privacy/`. Test the URL in
all four languages while signed out after every update. Google requires a working, globally accessible, read-only web page.
The Play app has the same policy under **Categories → Privacy policy**. The policy
names Shuo and uses the public tlahitte GitHub issue tracker for questions.
Confirm the contact is monitored. Keep private details out of issues.
To change the policy, update the four Play privacy XML files, run
`python3 scripts/play-privacy.py`, rebuild the app and redeploy the pages.

Review the following suggested declarations against the actual release.

| Form | Basis for the answer |
| --- | --- |
| App access | All features available without sign-in or special instructions. |
| Ads and advertising ID | No ads, ad SDK or advertising ID permission. |
| Data safety | No user data collected or shared by the Play build. No internet permission, analytics, remote service or account. Verify the user-directed export flow against the current form. |
| Account deletion | No accounts. Clear local storage or uninstall to remove local data. Exported files require separate deletion. |
| Health | Travel vocabulary includes emergency phrases. Shuo offers no diagnosis, medical advice, monitoring or health service. |
| Other declarations | Complete the content rating, actual target audience, government, financial and other applicable questions. Review the full library, including food, drinks and emergencies. |

Android's file picker lets the user explicitly select a local or cloud document
provider. JSON exports contain personal cards, favorites and timestamps in plain
text. The chosen provider handles the file. Shuo does not send a copy to the developer.
Reassess if a future build adds telemetry, connectivity, accounts or third-party SDKs.

## 4. Add the listing and test

- Copy the title, short description, full description and release notes from
  `listing/` for each locale. Use the shared icon, feature graphic and alt text in
  `graphics/`. The submission kit includes five 1080 × 1920 phone captures for
  each language in `screenshots/`. Upload them in numbered order.
- The feature graphic and app use Microsoft Fluent Emoji under the MIT license.
  License notices for Fluent Emoji, Lucide, Inter and Noto Sans SC accompany the
  app and kit. The original Chinese and pinyin come from the supplied travel
  workbook. Translations received AI review. Seek bilingual review for allergy
  and emergency phrases before relying on them in sensitive situations.
- Upload the signed bundle to internal testing. Review Console errors and
  pre-launch reports. Check airplane mode, language switching, picture negation,
  import/export, upgrade retention and a physical phone. Include a 16 KB
  page-size device when possible. Local validation included static alignment checks.
- For a personal account created after November 13, 2023, run a closed test with
  **at least 12 testers opted in continuously for at least 14 days**. Gather real
  feedback and apply for production access. Sideloads and internal tests do not
  count toward this requirement. Follow the account-specific Console dashboard.
- Promote the tested release, check country availability and submit for review.
  Only Google can confirm acceptance.

## Reference

[Target API](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en) ·
[16 KB alignment](https://developer.android.com/guide/practices/page-sizes) ·
[User data](https://support.google.com/googleplay/android-developer/answer/10144311?hl=en) ·
[Data safety](https://support.google.com/googleplay/android-developer/answer/10787469?hl=en) ·
[Store graphics](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en) ·
[Closed testing](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en)
