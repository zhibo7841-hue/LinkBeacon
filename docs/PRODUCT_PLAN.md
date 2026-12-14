# Product Plan

## Product identity

- Official product name: **LinkBeacon**.
- Brand signature: **LinkBeacon by LY**.
- Android `applicationId` and package identity remain `com.networktoolbox` so
  existing installations can upgrade without becoming a new app.
- `NetworkToolbox` is the former development name and remains in historical
  release records, technical identifiers, and compatibility-sensitive storage
  names where changing it would be misleading or break continuity.

## Project positioning

LinkBeacon is an open-source Android network analysis and troubleshooting toolkit. It helps users understand network status, run focused checks, and obtain troubleshooting references.

LinkBeacon is a network analysis tool, not an automatic troubleshooting or repair system. Its results provide observations and references; they do not claim to automatically identify every network failure or determine a single definitive cause.

## Target users

- Network enthusiasts who want direct access to network observations and tools.
- HomeLab users who need focused, repeatable local network checks.
- Network learners who want to inspect and understand network behavior.
- Network operations personnel and support personnel who need local diagnostic information and reports.

The product is intended to assist investigation, not to replace network administrators or other qualified support personnel.

Task 135 experience clarification (2026-10-22): prioritize directly
inspectable network measurements, efficient technical workflows, and
explanations available when useful. Clear labels, units, and accessible
controls support exploration and learning at different levels of experience.

## Product principles

- Open source and auditable.
- Privacy first: network diagnostics should be transparent about what is observed and why.
- No ads.
- No account required.
- Local first: diagnostic data and history remain on the device unless a future, explicitly approved capability says otherwise.
- Evidence before conclusions: show measured results and relevant context without overstating certainty.
- Focused scope: network analysis and troubleshooting assistance only.

## User experience principle

LinkBeacon prioritizes professional evidence and efficient operation, with technical
explanations and troubleshooting guidance available on demand:

- Make core network parameters and valid test results directly visible.
- Keep the default interface concise, focused on necessary data, actions and
  current status. Do not add redundant tutorials, suggestion cards, repeated
  reminders or pop-ups.
- Add prompts only when needed for permissions, errors, security, privacy or
  data-loss risks, or when explicitly requested by the maintainer. Preserve key
  network data, error states and necessary evidence.
- Offer general technical explanations and detailed troubleshooting guidance on
  demand, through existing detail and expansion mechanisms where practical.
- Retain concise source, uncertainty, cache and error qualifiers wherever they
  affect how a result can be trusted or interpreted. Connection, permission,
  request-failure and unknown states stay with the affected data by default.
- Preserve network terminology and key evidence when shortening copy.
- Consolidate repeated notices into concise supporting information, using direct
  workflows and existing detail surfaces with the fewest necessary steps.
- Support learning as well as professional use with clear bilingual labels,
  units, provenance, limitations and optional troubleshooting guidance on demand.
- Preserve accessibility, local-first privacy and conservative conclusions. Data
  density must not rely on tiny text, colour alone or fabricated certainty.

The Task 135 presentation hierarchy takes precedence where earlier summary-first
UI guidance would obscure key technical evidence. It does not remove existing
analysis functions, expand the approved v0.10.0 feature scope or authorize a
whole-app UI rewrite.

The maintainer's 2026-10-26 clarification (Task 182) governs new UI additions;
it does not authorize removing existing analysis functions or hiding necessary
permission, error, safety or evidence states.

Public documentation uses professional, constructive and welcoming language.
Describe supported workflows and evidence positively while preserving accurate
technical limitations, learning support, accessibility and privacy.

## Development testing and version acceptance

Maintainer-confirmed rules — 2026-10-26 / Task 182:

- **Default automated physical device:** Sony Xperia 1 II, Android 12.
  Routine small tasks run only the automated checks relevant to the change.
  When physical-device automation is needed, use this default rather than
  automatically repeating a full multi-device regression for each small task.
- After a complete version is finished, the maintainer performs acceptance on
  other devices. Development automation does not substitute for the
  maintainer's explicit version-acceptance confirmation.
- **Push, Merge, Tag and Release are prohibited until the maintainer explicitly
  confirms version acceptance.** Passing automated gates or completing a task
  does not satisfy that confirmation or automatically authorize these actions.
- Mark every untested Android version **Not Tested**. Keep actual historical,
  automated and maintainer acceptance evidence distinct; do not infer a pass
  from another Android version or device.

These rules govern future development and acceptance work without rewriting
past test/release records or changing approved feature scope. The existing
final signed-artifact representative-device RC gate remains in force; routine
task automation and final version acceptance are separate stages.

## Unified device-category evidence principle — Task 171 / 2026-10-25

All device categories use the same three assessment levels: **Confirmed (明确)**,
**Possible (可能)** and **Unknown (未知)**. This applies to computers/servers,
phones/tablets, routers/APs/network equipment, storage/NAS, printers, TV/media,
cameras, smart-home/IoT and other devices; it does not promise automatic coverage
of every category.

- Confirmed requires an explicit, attributable category declaration or comparably
  direct evidence. A device self-report is not identity, hardware or security
  authentication and must retain its source in details.
- Possible requires meaningful observed indirect evidence. Repeating weak clues
  does not turn them into confirmation. Missing or unresolved conflicting
  evidence stays Unknown; names, ports, service software and inventory truth are
  not substitutes for category evidence.
- Device name, device category, category level/source and service information
  are independent. A gateway is a network role; SSH, SMB or Web services do not
  establish Linux/server, NAS or physical router identity.
- User-assigned names and categories take priority. Preserve Notes, Favorite,
  WoL, persistent identity, History freeze and First/Last Seen ownership.
  Automatic category inference is not a new persistent identity key.
- Reuse the current C0 session owner for progressive updates: Unknown → Possible
  → Confirmed only when new valid evidence supports the change. Invalidated or
  conflicting evidence can remove a result; Stop, Rescan and network changes
  must reject late observations. Category mapping must not block host discovery.
- Keep the default list simple: name/IP, category (with a Possible qualifier or
  Unknown state), and necessary service information. Put detailed evidence and
  software versions in details, without scores or stacked confidence labels.

This is an accepted product principle, not an expansion of the v0.10.0 release
scope. Task 171 consolidates isolated QA only; NBSTAT, experimental PTR/SSH and
WSD do not become production-default sources. Production integration and actual
category coverage require separate acceptance. See
[the evidence matrix and QA review](V0.10_STAGE_B1_TASK171_CATEGORY_RULES.md).

## Functional scope

### In scope

- Network information and network overview.
- IPv4 and IPv6 information.
- IPv4 subnet calculation.
- Ping.
- DNS checks.
- TCP port tests.
- Reports.
- Local history.
- Future directions: LAN scanning, Wi-Fi analysis, SSL/TLS inspection, iPerf, and WHOIS.

### Out of scope

- Automatic network repair.
- A system that automatically and accurately diagnoses all network failures.
- A full SSH terminal.
- A Telnet terminal.
- SFTP.
- Unrelated general-purpose utilities.

## Roadmap

**Current release baseline — v0.10.1, published on GitHub and Google Play.**
On 2026-12-14 the maintainer confirmed delivery on both channels. Play Console
lists Production release `13 (0.10.1)` as available and submission 7 as
published. [GitHub release and signed APK](https://github.com/zhibo7841-hue/LinkBeacon/releases/tag/v0.10.1)

| Application ID | versionName | versionCode | minSdk | targetSdk |
|---|---|---|---|---|
| `com.networktoolbox` | `0.10.1` | 13 | 31 (Android 12) | 36 |

### v0.10.1 delivery record

The app supports English, Simplified Chinese, Indonesian, Spanish and
Brazilian Portuguese. Users can also follow the system language. Localization
covers tools, structured history and local TXT, Markdown and PDF reports.

- **Task 209** separated routed TCP-only responses from confirmed devices
  to reduce false positives and added Indonesian.
- **Task 210** fixed the Home network refresh after switching connections.
  Device names across subnets still depend on available naming evidence.
- **Task 211** added Spanish and Brazilian Portuguese. Android 17 QA in
  **211-A** identified layout and formatting issues. **211-B** fixed tool
  descriptions, diagnosis summaries, scan terminology and localized duration
  formatting, with targeted checks on Android 12.
- **Task 212** froze the signed candidate. Automated checks on Android 12
  covered the in-place upgrade, History, language selection, network refresh
  and the routed LAN fix.
- **Task 213** recorded the maintainer's manual acceptance of the candidate
  on Android 17 and published the signed GitHub APK.
- **Task 214** submitted the Play production update. **Task 215** confirmed
  both releases. See [DECISIONS.md](DECISIONS.md) for verification limits,
  including profile migration and testing of the APK delivered by Play.

### Open items without a version assignment

German and other languages remain candidates. Public internet speed testing
remains a research topic. MTU, MTR, DNS Benchmark and IPv6 subnet calculation
remain candidates. Track the Play trader declaration, deobfuscation mapping
and build optimization reminders, and future targetSdk 37 work separately.
These items have no approved implementation schedule or next-release scope.

### Previous cross-channel release

**v0.10.0 (2026-11-05 / Task 207) —
Comprehensive Tester Feedback Optimization.** GitHub: **Published**;
Google Play: **Published**, based on maintainer confirmation; bilingual privacy
policy: **Published**. The v0.10.0 version cycle is formally delivered.
At that checkpoint, submission 5 had not been independently inspected in
Play Console. The confirmation date does not establish the exact publication
time. See [DECISIONS.md](DECISIONS.md) for the original evidence.
Approved scope is unchanged: dedicated ESP enhancements remain deferred under
Task 192, Stage C is not included, and no v0.11.0 development is authorized.

### V0.1

The initial scope is frozen around a focused local diagnostic workflow:

- Dashboard and network overview.
- Network information.
- IPv4 subnet calculator.
- Ping.
- DNS.
- TCP port test.
- Reports.
- Local history.

### V0.2.0 — Released

The published v0.2.0 release was issued under the former NetworkToolbox name. Its published capabilities include:

- Enhanced Ping and DNS diagnostics.
- TCP Port Check and IPv4 subnet calculation.
- Enhanced network diagnostic reporting and local History.
- Improved Home network information, including IPv4/IPv6 presentation.
- LAN Scanner v1 with bounded automatic local-network scanning and custom IPv4
  start/end ranges.

The scope of the next version is TBD and requires a separate product decision.

### V0.2.x planning baseline

## V0.2 Network Diagnostic Enhancement

The goal of V0.2 was to evolve LinkBeacon from a basic network toolkit into a more capable network diagnostic tool, while keeping the local-first and evidence-based product principles.

### First phase: diagnostic capability enhancements

#### Ping enhancement

Planned capabilities:

- Continuous Ping.
- Custom Ping count.
- Stop an in-progress check.
- Packet loss rate.
- Minimum latency.
- Maximum latency.
- Average latency.
- Jitter.
- IPv4/IPv6 selection.
- Network quality evaluation.

#### DNS enhancement

Planned capabilities:

- A records.
- AAAA records.
- CNAME records.
- MX records.
- TXT records.
- TTL information.
- DNS server display.
- Query duration.

#### Diagnostic Report enhancement

The report is planned to evolve from displaying detection results into a structured fault-analysis report. Planned improvements include:

- Explanations of detection results.
- Possible causes.
- Troubleshooting suggestions.

The report must continue to communicate uncertainty clearly. It is a troubleshooting aid, not a definitive automatic diagnosis system.

### Second phase: LAN Scanner

The LAN Scanner is planned as a later core module for local-network device discovery and analysis.

The confirmed LAN Scanner v1 scope includes two ways to select the IPv4 range:

- Automatic scanning of the current eligible local network, retaining the current /24 safety limit.
- An optional inclusive custom start/end range limited to RFC1918 private IPv4 addresses and at most 254 hosts.

Both modes use the same bounded discovery pipeline. Custom ranges do not add a port scanner, new discovery protocol, cloud service, or database schema migration. Cellular and VPN networks remain unavailable for LAN scanning.

Planned capabilities:

- Subnet scanning.
- Online device discovery.
- IP/MAC information.
- Vendor identification.
- Basic service identification.

Potential follow-up capabilities include:

- Favorite devices.
- Wake-on-LAN.
- mDNS.

### V0.3.0 — Released

The confirmed v0.3.0 release covers **LAN Device Identification Phase 1** and
**Traceroute Phase 1**. The release has passed its regression gate and is now
published on GitHub.

- LAN device identification will enrich already discovered LAN hosts with
  evidence-backed Hostname / Reverse DNS, mDNS / Bonjour, and UPnP / SSDP
  information when the local network and Android platform make it available.
- Traceroute will provide cancellable IPv4, IPv6, and automatic path checks for
  a domain or IP target, with per-hop results and cautious basic interpretation.
- Device identification and Traceroute results must preserve their actual
  source and uncertainty. They do not alter the v0.2.0 LAN Scanner online
  decision or claim a definitive network fault from a missing response.

MAC/OUI lookup, cloud identification, Wake-on-LAN, deep fingerprinting,
Traceroute maps, GeoIP, ASN data, and MTR are not part of v0.3.0 Phase 1. See
`docs/V0.3_PLAN.md` for the approved development phases and release gates.

### V0.4.0 — Released

The confirmed v0.4.0 product direction is **Automatic Diagnostics Phase 2**
and **Diagnostic Report Phase 1**. This version will strengthen the evidence-
driven diagnostic workflow before considering unrelated tool expansion.

The formal v0.4.0 baseline is documented in `docs/V0.4_PLAN.md` and
`docs/AUTOMATIC_DIAGNOSTICS_V2_DESIGN.md`. The planned experience will combine
local network observations, focused existing probes, conservative rule-based
interpretation, understandable recommendations, and an inspectable local
report. Diagnostic Report Phase 1 will provide one complete report with a
user-facing summary followed by bounded technical details. The same local
snapshot can be copied as text, saved as PDF, or shared as a PDF.

v0.4.0 does not include automatic network repair, cloud AI diagnosis, account
requirements, report upload, Wi-Fi Analyzer, Wake-on-LAN, SSL/TLS inspection,
WHOIS, iPerf, IPv6 Traceroute, Traceroute History, MAC/OUI, ASN, GeoIP, or MTR.

The former NetworkToolbox v0.4.0 release is **Released**. The published GitHub Release and the
frozen `v0.4.0` tag contain this confirmed scope; no additional product scope
is implied by the release status.

### V0.5.x development line — Visual Refresh + LAN Device Management / Wake-on-LAN

The next development line is confirmed as a visual and device-management
refresh. It is intentionally expressed as a v0.5.x line rather than a locked
minor-version breakdown.

The v0.5 feature scope remains frozen for the LinkBeacon brand transition.
Branding and release metadata do not authorize Stable Identity V2, First Seen /
Last Seen, Multi-network management, Wi-Fi Analyzer, or any other additional
feature.

Core goals:

- **Visual Refresh Phase 1:** establish and incrementally adopt one
  LinkBeacon design system across the app shell and existing screens.
- **LAN Device Center:** provide a focused home for managing already discovered
  local devices through separately approved implementation phases.
- **Wake-on-LAN:** add a local-device wake action only after its product,
  permission, and safety details are separately confirmed.

The v0.5 app shell uses three top-level destinations: **Home**, **Tools**, and
**Devices**. Home remains the concise network-status entry point, Tools remains
the home for the confirmed network utilities (including Wi-Fi Analyzer when it
is separately implemented), and Devices is the long-term entry point for the
LAN Device Center. Phase 2A now adds the approved Device Detail and local
Favorites foundation on top of the existing LAN Scanner state; it remains a
current-network device-management surface rather than a duplicate discovery
implementation.

The shared app Drawer provides three app-level secondary destinations:
**History**, **Privacy & Data**, and **About**. History is the unified home for
results from Ping, DNS, TCP, and automatic diagnostics; it is not a tool card
inside Tools. The current product has no user-facing Settings entry because it
has no confirmed configurable settings. A Settings destination may be
reintroduced only when a real configuration need is approved.

Tools uses a user-task-oriented taxonomy rather than a pure protocol or OSI
taxonomy:

- **Connectivity & Path**: Ping, TCP Port Check, and Traceroute.
- **Resolution & Services**: DNS Lookup and future service-oriented checks.
- **Network & Address**: IPv4 subnet calculation and LAN Scanner, plus future
  network-structure tools.
- **Performance**: shown only when an implemented performance tool such as
  iPerf exists.
- **Diagnostics**: the cross-tool Network Diagnostic entry.

The earlier app-shell change alone did not authorize Favorites, Wake-on-LAN,
MAC/OUI, device management, or any new discovery behavior. The Phase 2A scope
below is the separate approval for the limited Device Detail and Favorites
foundation; all other capabilities remain subject to their own product and
implementation decisions.

### V0.5 Phase 2A — LAN Device Center: Device Detail + Favorites Foundation

Phase 2A adds a conservative, local-only device-management foundation to the
top-level Devices surface:

- Read-only Device Detail for discovered devices and saved favorites.
- Local Favorites with immediate star toggle and Room persistence.
- Conservative identity matching that prefers a valid MAC, then a reliable
  protocol identity, and otherwise uses a network-scoped IPv4 identity.
- Opaque network scoping so favorites from a different local network are not
  mixed into the current Device Center.
- A favorite not observed in the current scan is shown as `本次未发现`; it is
  never presented as proof of being offline.
- Rescans update last-known metadata only when the conservative identity and
  network scope match.

Phase 2A does not add user-defined names or notes, automatic port scanning,
operating-system inference, background scanning, new discovery protocols,
Wake-on-LAN, or any cloud/account flow. Wake-on-LAN remains a later phase and
requires a separately confirmed data, permission, and safety design.

All new functionality must be introduced within the shared design system so
that the project does not continue accumulating inconsistent page styles and
visual debt. This line preserves the existing local-first, privacy, and
evidence-based product principles; it does not authorize automatic repair,
cloud analysis, or a new unrelated tool.

### V0.5 Phase 2B — LAN Device Center: Saved Device Profile and Custom Device Name

Phase 2B extends the Phase 2A Device Detail and Favorites foundation into a
generic local Saved Device Profile. The approved scope includes:

- Device Detail with an edit action for a user-defined display name.
- A saved profile that can independently retain `isFavorite` and `customName`.
- Local Room persistence for profile identity, network scope, last-known
  observation metadata, favorite state, and custom presentation name.
- Conservative identity matching using the existing MAC, protocol, and
  network-scoped IPv4 rules. This phase does not change the matching strategy.
- A display-name resolver whose priority is custom name, detected hostname /
  mDNS / UPnP identity, then the neutral unknown-device fallback.

Custom names are presentation overrides only. They do not rename a device,
alter detected hostname / mDNS / UPnP values, or create a new discovery
mechanism. A custom name may remain saved even when the device is not a
favorite; removing a favorite therefore does not remove a custom name, and
clearing a custom name does not clear the favorite flag. Ordinary scans only
enrich an existing profile and never create profiles for every discovered
host. Network scope continues to prevent a profile from being shown as the
same device on another local network.

This phase remains local-first and does not add notes, quick actions, device
type inference, background scanning, cloud/account behavior, or new
permissions. Wake-on-LAN remains the next separately approved phase and is
not implemented or implied by this custom-name work.

### V0.5 Phase 2C — LAN Device Center: Scan Session and Saved Profile Consistency

Phase 2C separates the transient result of a scan from the local profile that a
user intentionally saved:

- A `LanScanSession` is scoped to one captured network scope and opaque network
  fingerprint. Its observations, progress, completion state, and summary only
  describe that scan session.
- When the active network fingerprint changes, the old session is cancelled or
  invalidated immediately. Old observations, completion counts, and elapsed
  time are cleared; the app does not automatically start a scan on the new
  network.
- Saved device profiles remain local and persist across scans and app restarts.
  They mean that the user recognizes a device, not that the device is currently
  online. Profiles are shown only for the current eligible network scope before
  a scan and use neutral states such as `尚未进行本次扫描` or `本次未发现`.
- A completed session merges current observations with matching saved profiles
  without duplicating a device. Current observation metadata remains current;
  custom names and favorite state remain profile data. Ordinary discoveries are
  not auto-saved.

Phase 2C keeps the existing conservative discovery evidence and local-only
storage. It does not add Wake-on-LAN, quick actions, notes, device-type
inference, background or periodic scans, a historical network manager, new
discovery protocols, or a new Room migration. The Device Center and Tools LAN
Scanner share the same session boundary and presentation primitives while
retaining their existing page roles and range-selection boundaries.

### V1.0

Release scope and readiness criteria are not yet defined. The future directions listed above are not commitments for this release.

## SSH/Telnet boundary

SSH/Telnet-related scope is limited to service discovery, port detection, and basic identification. LinkBeacon is not an SSH or Telnet client. It will not provide a complete interactive SSH terminal, SFTP, a Telnet client, terminal session management, or related remote-shell workflows.

## Privacy principles

- Collect and display only information needed for the selected diagnostic.
- Explain permissions and capability requirements before requesting them where practical.
- Keep reports and history local by default.
- Do not require an account for the core product.
- Do not include advertising or hidden tracking as part of the product principles.
- Do not present network observations as more certain than the available evidence supports.

### Unified privacy-policy maintenance

Maintain one bilingual privacy policy based on actual data practices, not
mechanically on App `versionName`. Version-only releases, UI polish, bug fixes,
performance improvements and internal refactoring normally require no policy
change when data practices stay the same. Changes to sensitive permissions,
collection/external transmission, ads/analytics/remote-log SDKs, accounts/cloud
sync, retention/deletion, export/share rules, third-party services or probe
payloads/recipients must trigger privacy review. Decide from the actual impact
whether to update the policy, Google Play Data Safety, in-app disclosures and
related documents; review does not automatically require rewriting them all.
Disclose material differences between app versions in the relevant clauses,
including retained legacy-data risks. This maintenance principle adds no feature
scope and does not approve a candidate policy's public deployment or Console
declaration.

GP-09P (2026-10-12) separately authorizes publication of the reviewed bilingual
unified policy through the existing manual Pages workflow. It is now
**Deployed / Verified**, run 38155546033, with both public HTML/CSS response hashes
matching approved files. This policy-only approval does not approve Data Safety
answers or Play submission, release v0.9.1, or authorize v0.10.0. See the current
[policy deployment checkpoint](play/PRIVACY_POLICY_REVIEW_AND_DEPLOYMENT.md#18-gp-09p--approved-unified-policy-publication-2026-10-12).

### V0.5 Phase 2C-A — LAN Scanner and Device Center role separation

- LAN Scanner is a one-shot scan tool and shows only observations produced by
  the current scan session. A matching saved profile may enrich an observed row
  with custom name and favorite state; unmatched profiles are never appended.
- Device Center is the persistent current-network device-management surface.
  It shows current-scope saved profiles before scanning and separates current
  observations from saved profiles not observed after a completed scan.
- During scanning, unmatched profiles remain neutral `等待本次扫描结果`.
  Stopped or failed scans use incomplete-coverage wording and never infer
  offline status.
- Both entry points share scan-state actions and visual hierarchy while keeping
  the scanner's current/custom range boundary and Device Center's
  current-network-only boundary.

This clarification does not authorize Wake-on-LAN, quick actions, notes,
background scans, new discovery protocols, or a Room schema change.

### V0.5 Phase 2D — Wake-on-LAN Phase 1: Manual local wake

Wake-on-LAN Phase 1 is now part of the current v0.5 mainline scope. It is a
manual, local-only action available from an existing LAN Device Detail page.
The approved scope is deliberately narrow:

- The user may enter or edit a valid unicast device MAC address. Colon,
  hyphen, and plain-hex input are normalized to uppercase colon notation.
- The MAC address and a user-valid UDP port are persisted as part of the
  existing `SavedDeviceProfile`. A profile may therefore exist only because
  it has a Wake-on-LAN configuration; it does not need to be a favorite or
  have a custom name.
- The app resolves the current eligible Wi-Fi/Ethernet IPv4 network and its
  directed broadcast at send time, then sends one standard 102-byte Magic
  Packet through that current physical LAN network. The default UDP port is
  9, while ports from 1 through 65535 may be configured.
- The Device Detail action reports only that the wake packet was sent. Packet
  delivery is not proof that the device powered on or became reachable.

Phase 1 does not include final wake verification, remote-Internet wake,
DDNS/cloud access, background or scheduled wake, automatic support detection,
automatic sending, SecureOn passwords, cellular broadcast, IPv6-only wake,
or a separate Wake-on-LAN history record. VPN environments must use the
current eligible physical LAN binding; a VPN or another active-network
shortcut must not be treated as a local broadcast target. The action does not
run from Device Center cards, Quick Actions, Ping, TCP checks, or
diagnostics, and it does not add a new discovery protocol or alter LAN scan
evidence.

### V0.5 Phase 2E — Wake-on-LAN Phase 2: Device Center Quick Wake

Wake-on-LAN Phase 2 adds a compact, manual Quick Wake action to saved device
profiles in the current-network Device Center. It is an extension of the
Phase 1 local wake path, not a new sender or discovery mechanism:

- A Quick Wake action is shown only for a saved profile with a valid unicast
  MAC and valid UDP port, when that profile belongs to the current eligible
  local network and is not observed in the current scan.
- The action reuses the existing Phase 1 validation, current-network scope
  check, directed-broadcast resolution, Magic Packet sender, and one-shot
  success/failure feedback. `唤醒包已发送` reports packet handoff only; it
  does not claim that the device powered on or became reachable.
- One-time scan observations and currently discovered devices do not expose a
  Device Center Quick Wake button. A saved profile without Wake-on-LAN
  configuration remains an ordinary profile and is configured from Device
  Detail.
- The action remains local and manual: no scheduling, batching, repeated
  broadcast, WAN/Internet wake, cloud relay, router proxy, automatic scan,
  wake verification, new permissions, or separate persistence is introduced.
  Cellular and ineligible network-scope contexts do not send a packet.

This phase keeps the existing Device Center ordering, scan state, profile
fields, and History behavior unchanged. A Quick Wake action does not mutate a
profile, trigger another probe, or create a detection-history record.

## V0.6.0 — Full Bilingual Release

Status: **Feature Scope Frozen / RC1 Release Ready**. The released v0.5.0 APK
remains the latest stable release until the separately authorized v0.6.0
publication task is complete.

v0.6.0 is the formal Full Bilingual Release. Its frozen product scope is:

- English and Simplified Chinese in one APK.
- Follow system language and explicit App Language Settings.
- Android 12, Android 13, and Android 16 compatibility.
- Core UI localization across the existing app shell and tools.
- Dynamic diagnostic findings, explanations, and recommendations localization.
- Localized History presentation without rewriting legacy records.
- Localized text and PDF reports, Copy, and Share output.
- Backward-compatible Legacy History fallback behavior.
- English-primary and Simplified-Chinese GitHub documentation.

The v0.6.0 scope is frozen. After this freeze only release blockers,
compatibility fixes, and documentation fixes are permitted. Stable Device
Identity, First Seen / Last Seen, Wi-Fi Analyzer, multi-network management,
additional languages, and other candidate features are explicitly outside
v0.6.0.

- Ship one APK supporting Simplified Chinese and English. The default is
  continuously following the system language preferences, not remembering
  only the installation-time language. Allow explicit System / 简体中文 /
  English selection and a return to following the system.
- Place the language control at Drawer -> Settings -> Language. This is the
  confirmed configuration need that justifies a minimal Settings destination;
  it does not restore a Settings bottom tab, occupy Home, or authorize other
  settings. The released v0.5 Drawer description above remains historical.
- Cover user-facing interface, diagnostic explanations, compatible history
  presentation, errors, accessibility, and newly generated text/PDF report
  exports. Language must not change network evidence,
  diagnostic rules, status meaning, device identity, or stored user data.
  Preserve user-created names, SSIDs, hostnames, protocol values, and old
  history. Legacy text without sufficient structured meaning remains original
  text rather than receiving an invented translation or diagnosis.
- Use English-first GitHub presentation: `README.md` is the primary English
  introduction and `README.zh-CN.md` is the Chinese counterpart, with language
  links at the top of both. Internal development documents do not require
  wholesale translation. This file remains the sole formal product-scope
  baseline; a translated README is not another product plan.
- Preserve `com.networktoolbox`, upgrade continuity, local-only persistence,
  existing permissions, network behavior, and the no-account/no-upload
  principles. Do not describe the current APK as bilingual before end-to-end
  implementation and acceptance are complete.

[I18N_SCOPE_AUDIT.md](I18N_SCOPE_AUDIT.md) records the implementation audit and
recommendations. Its proposed APIs, work packages, and compatibility mechanics
are not additional accepted product decisions or completed functionality.

Implementation progress (Task 082, development only): Task 081 locale foundation
and English/Simplified Chinese Core UI resources are implemented, including the
outlined Language setting. Dynamic diagnostic explanations, old History prose,
PDF/Text report bodies, bilingual GitHub docs and Android 12 runtime acceptance
remain pending. This does not change product scope, version or the released v0.5.0
APK; detailed verification remains in I18N_SCOPE_AUDIT.md.

Task 083 implementation progress: optional diagnostic message metadata and
English/zh-Hans presentation, structured History summaries, and fixed-locale
Text/PDF report formatting are implemented and passed automatic gates and the
maintainer-authorized G8142 Android 13 acceptance; no complete bilingual Release
claim is made. Legacy prose remains preserved where structure is insufficient. Scope,
version and the released APK are unchanged; Android 12 runtime verification and
GitHub bilingual documentation remain deferred.

Task 084 implementation status: bilingual runtime acceptance is complete on the
maintainer-designated real Android 12 / API 31 test phone (reported by ADB as Sony
XQ-AT72). AppCompat locale persistence, SYSTEM matching, English, Simplified
Chinese, Japanese fallback, Traditional-Chinese non-matching, in-place upgrade,
controlled user-data continuity, dynamic History and three real DocumentsUI PDF
exports passed. No production-code, scope, version or released-APK change was
required. GitHub bilingual documentation and the full bilingual release candidate
remain future release work.

Task 085 implementation status: GitHub bilingual documentation is complete.
`README.md` is the English primary introduction and `README.zh-CN.md` is the
structurally aligned Simplified Chinese counterpart. Both distinguish the stable
v0.5.0 Release from ongoing bilingual work on main and retain this document as the
only product-scope baseline. `CONTRIBUTING.md` is English-first and welcomes English
or Chinese contributions. Runtime code, product scope, version, Tag and Release are
unchanged; the full bilingual release candidate remains pending.

Task 086 release status: the maintainer has selected v0.6.0 for the completed
bilingual capability and frozen the feature scope above. RC preparation may
change release metadata and documentation, but it does not authorize another
feature, language, Tag, or GitHub Release. The exact signed RC artifact must pass
the separately authorized representative-device full bilingual regression
before publication.

Task 087 release-gate status: the exact signed v0.6.0 RC1 completed the full
bilingual regression on the selected representative physical device, Sony
XQ-AT72 / Android 12 / API 31, including the official signed v0.5.0 in-place
upgrade and user-data continuity. RC1 is Release Ready. Android 13 and Android
16 retain their earlier real-device development compatibility evidence; the
accepted release policy does not require repeating the full final-artifact RC
matrix on every supported Android version. This changes release acceptance
procedure only and does not alter the frozen v0.6.0 product scope.

## V0.7.0 — Device Center Enhancement

Status: **Released**. The published v0.7.0 artifact is byte-for-byte identical
to the signed RC1 that passed representative full regression on Sony XQ-AT72 /
Android 12 / API 31. Release status does not expand the frozen feature scope.

Implementation status: **Device Center V2 development complete**. The
conservative match-result contract and additive Room v4 -> v5 profile schema
are in place. Device Type with Material icons, local Notes, truthful First/Last
Seen and current/last-address semantics, localized search, and
English/Simplified Chinese Device Detail presentation are implemented. Task 094
completed real Android migration instrumentation, an in-place Room-v4-to-v5
upgrade, profile-retention checks, and final representative-device regression
on Sony XQ-AT72 / Android 12 / API 31. This marks the bounded v0.7 Device Center
Enhancement feature set complete. The release-candidate preparation may change
version metadata and release documentation, but it does not authorize another
runtime feature or a public Release.

v0.7.0 strengthens the existing LAN Device Center rather than adding a broad
set of new network tools. Its confirmed direction is:

- safer, evidence-first saved-device association that prefers an unconfirmed
  or duplicate profile over transferring user data to the wrong device;
- user-maintained Device Type with a consistent Material-style type icon;
- local plain-text Device Notes;
- truthful First Seen / Last Seen and Current address / Last observed address
  semantics;
- clearer separation of current scan observations and managed profile state;
- additive, backward-compatible migration with tests preserving Favorites,
  Custom Names, Wake-on-LAN configuration, and existing observation metadata.

First Seen is limited to managed profiles. v0.7.0 does not create a persistent
observation record for every scanned host. It also does not add background
presence monitoring, online/offline claims, a presence timeline, a full
multi-network manager, cross-network automatic merging, or a complex manual
Merge/Split workflow. Detailed design and audit findings are recorded in
[DEVICE_CENTER_V2_DESIGN.md](DEVICE_CENTER_V2_DESIGN.md).

The confirmed version route after v0.7.0 is:

- **v0.7.0 — Device Center V2:** Released.
- **v0.7.1 — Device Center Polish + Port Scan:** Released; Scope Frozen.
- **v0.8.0 — SSL/TLS + Website Diagnostics:** Released; Scope Frozen.
  TLS / Certificate Core, Website Diagnostics Core, their user-facing UI, and
  versioned local History are complete. Final Android 12 regression and Android
  16 compatibility spot checks passed. Report/PDF/Share and Automatic Diagnosis
  integration remain deferred to separately authorized work. The exact signed
  RC1 passed representative full regression on Sony XQ-AT72 / Android 12 / API
  31 without runtime changes. The published APK is byte-for-byte identical to
  that signed RC1. The subsequent v0.9.0 — Wi-Fi Analyzer release is recorded below.
- **v0.9.0 — Wi-Fi Analyzer:** **Feature Complete; Scope Frozen; Released.** The
  platform/permission, observation-freshness, and Phase 1 scope baseline is
  [WIFI_ANALYZER_DESIGN.md](WIFI_ANALYZER_DESIGN.md). Platform / Domain Core,
  UI / Permissions, UX Polish, Basic Channel Overview, and Final Regression
  are complete on the Android 12 full-regression and Android 16 compatibility
  devices. Basic Channel Overview is the final v0.9 Phase 1 channel view;
  Full Channel Graph, Best Channel, Wi-Fi History, and Report integration are
  deferred. The frozen signed RC1 completed representative full regression on
  Sony XQ-AT72 / Android 12 / API 31 in Task 125. Task 126 repaired the six
  independent test-only instrumentation blockers and passed repeat/full QA,
  scoped/full JVM, lint and Debug gates without production Runtime changes or
  changing RC1 bytes. Representative Full RC and Release Gate are PASS. The
  formal GitHub Release was published at `2026-10-09T13:31:54Z`; Task 128
  downloaded and verified its APK and checksum. The published APK is
  byte-for-byte identical to the frozen signed RC1 that passed representative
  full regression; the `v0.9.0` tag remains on `b124719`. See
  [V0.9_RELEASE_READINESS.md](V0.9_RELEASE_READINESS.md). Android 16 Task 123
  compatibility evidence remains supplemental development evidence, not an
  exact-RC1 full regression. The approved next maintenance scope is v0.9.1
  below; v0.10.0 was not yet approved at that historical checkpoint; see the 2026-10-22 decision below.

The v0.7.0 release scope is frozen to the Device Center Enhancement described
above. It does not include SSL/TLS or Website Diagnostics, Wi-Fi Analyzer,
multi-network management, background presence monitoring, another identity
system, a presence timeline, a Merge/Split UI, a Device Type filter, or any
unrelated network tool. The first signed candidate must be kept byte-for-byte
frozen for representative-device full RC regression. Any later runtime code,
Android resource, manifest, runtime Gradle, dependency, or native change
invalidates that candidate and requires a newly built RC number.

## Confirmed direction after v0.7.0

**v0.7.1 — Device Center Polish + Port Scan** is released. It is a focused
continuation of the v0.7 Device Center line and does not change the released
v0.7.0 scope. **v0.8.0 — SSL/TLS + Website Diagnostics** and
**v0.9.0 — Wi-Fi Analyzer** are released with frozen scopes. GP-06B approves
only the v0.9.1 compliance-maintenance scope below. v0.10.0 was not yet approved at that historical checkpoint; see the 2026-10-22 decision below.

The v0.8.0 design audit is complete. Its planning baseline is
[WEB_DIAGNOSTICS_DESIGN.md](WEB_DIAGNOSTICS_DESIGN.md): two user-initiated
tools, SSL/TLS Check and Website Diagnostics, share typed DNS/TCP/TLS/
certificate/HTTP evidence while retaining conservative interpretation,
system-trust semantics, local-only result storage, cancellation, network-change
protection, and bilingual progressive disclosure. Task A's TLS / Certificate
Core, Task B's Website Diagnostics Core, and Task C's two independent Tools
routes and bilingual progressive UI are complete. Task D's immutable,
versioned local History snapshots and read-only saved-result presentation are
complete: one completed tool run creates at most one row, and opening History
never repeats network I/O or analysis. Report/PDF/Share and Automatic Diagnosis
integration remain deferred. Final regression passed on Sony XQ-AT72 / Android
12 (API 31), including an in-place signed validation install with preserved
application identity and user data. TLS Healthy and Website Healthy
compatibility spot checks also passed on Sony XQ-FS72 / Android 16 (API 36).
v0.8.0 is Feature Complete, Scope Frozen, and Released. The exact frozen signed
RC1 completed representative full regression on Sony XQ-AT72 / Android 12 / API
31 without runtime changes. The published APK is byte-for-byte identical to
that RC1. This status does not change the v0.7.1 release or the v0.9.0 Wi-Fi
Analyzer reservation.

Device Edit Polish provides one `Edit Device Profile` entry for the three
user-owned profile fields: Custom Name, Device Type, and Notes. Device Detail's
Local Profile section remains primarily informational. Favorite stays an
independent preference, Wake-on-LAN stays an independent configuration, and
Ping, Port Check, and Port Scan remain Network Checks rather than profile-edit
fields.

Port Scan Phase 1 is a bounded TCP Connect scan launched from Device Detail or
Tools into one shared page. Its confirmed scope is:

Implementation status: the shared TCP Connect Core, bilingual Tools / Device
Detail UI, performance calibration, and the representative full RC regression
on Sony XQ-AT72 / Android 12 are complete. The exact frozen signed RC1 passed
the release gate without runtime changes and was published byte-for-byte as the
formal GitHub Release asset. v0.7.1 is **Released** and its scope remains
**Frozen**.

- Quick Scan based on the audited 24-port common-service catalog.
- A custom inclusive Start Port / End Port range within `1..65535`; full-range
  scanning is not the default.
- Bounded concurrency with cancellation/stop. The final concurrency value is
  determined by implementation review and real-device testing, not a product
  promise.
- Open ports shown first, with closed/no-response outcomes summarized rather
  than rendering tens of thousands of rows by default.
- Optional common-service hints derived from port numbers. A hint is not
  protocol confirmation or device identification.
- No raw SYN scan, complex service fingerprinting, or per-port TCP History.
  Phase 1 stores no Port Scan History and does not feed Automatic Diagnosis.

The v0.7.1 Must Have scope is Unified Device Profile Editing (Custom Name,
Device Type, and Notes), standalone and Device Detail Port Scan entry points,
Quick Scan, custom ranges within `1..65535`, bounded/cancellable TCP Connect
scanning, network-change protection, open-port presentation, common-service
hints, bilingual UI, and performance/real-device validation.

v0.7.1 does not include SSL/TLS, Website Diagnostics, Wi-Fi Analyzer, UDP or
SYN scanning, service fingerprinting, banner grabbing, Port Scan History, or
Automatic Diagnosis integration. **v0.8.0** is reserved for SSL/TLS + Website
Diagnostics, and **v0.9.0** is reserved for Wi-Fi Analyzer.

## v0.9.1 — Google Play Compliance Maintenance

Status: **Released / Scope Frozen / Representative Full RC PASS /
Release Gate PASS — RELEASED** (GP-11 closeout, 2026-10-12). The frozen Signed RC1
completed the full
representative regression on Sony XQ-AT72 / Android 12 / API 31, including
formal v0.9.0 in-place upgrade and data continuity. The formal GitHub Release
was published at `2026-10-12T11:45:42Z` (19:45:42 Asia/Shanghai). GP-11 actually
downloaded its APK and checksum and verified that the published APK, prepared
Final APK and accepted Signed RC1 are byte-for-byte identical. The immutable
`v0.9.1` annotated tag remains on `bf9dc5925e17ac47e982ef5b6f20cac747f94853`.
v0.9.0 remains **Released**. v0.10.0 was **not yet approved** at that historical checkpoint (see the 2026-10-22 decision below).

This maintenance release closes in-app full-policy access without changing
the network-tool scope or data handling. Must Have:

- Full-policy access in the existing Privacy & Data secondary page.
- English / Simplified Chinese URLs matched to effective app resources,
  including Follow system, script/list matching and unsupported-language fallback.
- Accurate bundled summaries distinguishing local History/report snapshots and
  managed profiles, developer uploads, necessary functional network requests,
  Wi-Fi/location-related access, and deliberate export/share.
- Standard browser launch with no-handler/denied-launch feedback; offline
  summaries and localized policy-URL copy with success/failure feedback.
- Bilingual, navigation, recreation, permission-boundary, accessibility and
  Android compatibility tests using isolated QA data where applicable.

The strategy is the published online full policy plus concise offline summaries,
not a bundled duplicate of the complete policy. No automatic browser launch,
URL prefetch, new probe, collection, permission or SDK is authorized.

Excluded: new network tools, Device Center expansion, Saved Device deletion,
History expansion, Room migrations, Billing, Play Console operations, PEPK,
Upload Key registration and signing changes. Public policy maintenance is a
separate reviewed action; existing pages/date/URLs remain unchanged here.

GP-07 verifies code 11 was not used in prior project Git history or retained
release APKs, then prepares **0.9.1 / versionCode 11**. Application ID
`com.networktoolbox`, minSdk 31, targetSdk 36, Room version 5, permissions,
dependencies and the existing App Signing Key are unchanged. The signed
candidate's Runtime is now frozen; any Runtime correction requires a new RC
and renewed verification. See [v0.9.1 Readiness](V0.9.1_RELEASE_READINESS.md).

The implementation gate passed full JVM tests, lint, Debug/AndroidTest builds,
isolated bilingual Privacy and Wi-Fi/navigation/locale instrumentation, and
actual browser/copy/return/layout checks on Sony XQ-AT72 / Android 12. GP-07
reran the automated gates and performed isolated QA development spot checks;
these are not the final signed-artifact Full RC. Android 16 was unavailable
and v0.9.1 compatibility is not claimed as verified.

GP-08 now closes the representative gate using that **same frozen Signed RC1**:
History/profile/Favorite/Notes/WoL/language continuity, bilingual Privacy and
real policy browser/copy/offline/layout checks, permission/navigation and
existing-tool Smoke passed. Fresh JVM/lint and isolated QA instrumentation also
passed; no Runtime or artifact change. Android 16 spot remains **Pending / Not
Tested**, not a second Full RC blocker or an exact-artifact PASS.

GitHub release finalization is complete with the unchanged accepted Signed RC1.
At the **GP-11 historical checkpoint**, Google Play preparation/submission gates
were still pending. Current channel status is recorded separately below; GitHub
Released is not Google Play Production Published.

### Google Play channel status — GP-13C

Recorded 2026-10-13 (Asia/Shanghai): **Internal testing Active**, release
**0.9.1 (11)**. The maintainer reports **Sony Xperia / Android 16 Basic Device
Acceptance PASS**: joined testing, Play Update -> Open, normal startup, existing
History/favorites/notes retained. This is real user feedback, not independent ADB
or exact-artifact verification. **Android 16 Full Regression: Not Completed**;
the existing **Android 12 GP-08 Representative Full RC PASS** is unchanged.

Signing/build/AAB upload checks had passed according to the supplied baseline;
the final Upload-Key-signed AAB's existing size/hash remain unchanged. See
[Play acceptance record](play/PLAY_INTERNAL_TEST_VERIFICATION.md) for the separate
artifact/certificate baseline and unverified items. **Google Play Production:
Not Published**. Data Safety remains **Draft / Pending Maintainer Review** in
the repository; Production gates require separate review/authorization. No
Console, Closed Testing, declaration, pricing, Runtime, artifact or version
change is performed by this documentation closeout. Product scope, version
route and GitHub Released status are unchanged; v0.10.0 was not yet approved at that historical checkpoint; see the 2026-10-22 decision below.

## v0.10.0 — Comprehensive Tester Feedback Optimization

**Status: Published on GitHub and Google Play; version cycle formally delivered
(Task 207, recorded 2026-11-05).** GitHub publication completed on 2026-10-30
(Task 204); bilingual privacy policy publication completed on 2026-10-30
(Task 203). Google Play publication is maintainer-confirmed; Submission ID 5's
final Console state and actual publication date are not independently verified.
Approved Stage A/B scope, Stage D technical acceptance and Task 192 dedicated
ESP deferral remain unchanged; Stage C is not included.

Release completion does not close DISCLOSURE-010 or certify all data processing
as compliant. Existing Data Safety decisions and internal risk records remain.
Earlier dated preparation and channel records below are historical checkpoints,
not the current delivery status. No next-version work is authorized.
Approved as a coordinated quality-focused
response to the October 2026 closed-test feedback and v0.9.1 source audit.
This current approval supersedes older historical notes saying v0.10.0 was
not yet approved. It does not change any prior release artifact or history.

**Goal:** make the network toolbox more usable, understandable and reliable
while maintaining conservative evidence, no ads/accounts, local-first data
handling and English/Simplified Chinese support. Internally complete the
stages with separate gates; aim for one stable user-facing v0.10.0 release
rather than several hurried releases.

### Stage A — UX, device list, exports and clarity (Must Have — Development Complete)

Task 134 closes this development stage after Tasks 130–133 source review,
local/remote automated gates, Android 12 development evidence and Android 16
supplemental acceptance. See [Stage A audit](V0.10_STAGE_A_AUDIT.md).
ES Text Editor remains a documented receiver compatibility failure; cloud SAF
providers, natural low-memory termination and unexercised environments remain
Not Tested. Development Complete is not universal compatibility, approval to
merge Draft PR #1, or the Stage D signed-artifact release gate.

1. **Quick Tools / Tools layout:** equalize same-row card height, icon, title
   and description alignment; handle narrow displays, larger font scales,
   long EN/zh labels, accessibility targets and light/dark appearance without
   a whole-app redesign.
2. **LAN Scanner / Device Center filters:** add identified vs unknown
   identity filtering and clear filtered/total counts and empty states,
   preserving current All / Discovered / Not Discovered / Favorites,
   local-only search, current-session results versus persisted profiles,
   network scope, stop semantics, device identities and Last Seen. An
   unknown result is lack of reliable identification, not proof of failure.
3. **Automatic-diagnosis TXT / Markdown files:** user-initiated save/share
   in both languages for live and restored immutable reports. Reuse actual
   report facts and locale; preserve existing Copy and PDF. No re-probe
   on opening saved History, implicit upload or uncontrolled storage.
   Use Android SAF/document-share permissions, MIME/filename validation,
   privacy warning, failure/cancel handling, Unicode and long-text tests.
4. **Plain-language troubleshooting guidance:** clearer observed state,
   uncertainty, likely causes, limitations and next checks; preserve
   expandable technical evidence. No definitive diagnoses from ICMP,
   HTTP 4xx/5xx, cached Wi-Fi, VPN presence or non-discovery alone.
5. **Reliability audit:** investigate History save errors/feedback, lists,
   filtering, navigation and Activity recreation; address reproducible
   defects with tests. Performance risk without measurements is not
   itself proof of a bug; migrations require separate evidence/review.

### Stage B — Network analysis enhancements (accepted delivery within approved scope)

Task 134 provides the [technical design and task split](V0.10_STAGE_B_DESIGN.md).
That document records the historical preparation checkpoint; subsequent approved
implementation tasks and Task 197 overall acceptance supersede its old runtime
status. Protocol-specific approval and privacy/release boundaries still apply. The scope below incorporates the explicit
Task 192 deferral; all other approved functional scope is unchanged.

1. **Device recognition — common terminals and smart home:** prioritize effective
   automatic names for computers, phones and tablets, general device recognition
   and actually observed smart-device clues. Dedicated ESP32/ESP8266 and ESPHome
   recognition enhancements are deferred under Task 192, outside v0.10.0 Must Have;
   see [the retained future candidate](#deferred-recognition-candidate--task-192).
   Follow the Task 146 C0 direction clarification below; new-source defaults
   remain subject to their existing approval gates.
   Improve bounded PTR, mDNS and SSDP/UPnP observations and cautious service hints.
   Explain identity sources and unknown states, preserve user-assigned
   names/types. Do not promise full recognition or infer device model
   from IP, port or guessed MAC vendor; no cloud OUI upload.
2. **Wi-Fi Analyzer explanation:** contextual RSSI, bands, observed AP
   counts, channel, fresh/cached state, location permission and device
   limitations, with useful next-step diagnostics. AP count is not
   measured interference, airtime, distance, throughput or a guaranteed
   Best Channel. Keep transient SSID/BSSID observations local.
   Follow the professional-data-first single-page
   [Wi-Fi review specification](V0.10_STAGE_B_WIFI_DESIGN.md): retain current
   connection and Networks / Channels, make BSSID/RSSI/band/channel easy to
   verify. Maintainer-confirmed Task 188 (2026-10-28) supersedes the old
   per-card grading/teaching presentation: actual measured data first, no default
   subjective RSSI quality labels, repeated observation ages or teaching controls.
   Retain necessary permission, cache, failure and uncertainty states. Expand
   real technical parameters, sources and observation times on demand. Current
   connection and scanned-AP facts remain independent; never invent current-link
   Channel Width. Search, filters, refresh, Channels and scan lifecycles remain.
   Task 188 also confirms Device Detail order: overview, editable local profile,
   network checks, Wake-on-LAN, basic information, observations, recognition.
   Remove only the redundant relationship card, not identity/scope facts.
   Saving a blank/whitespace WoL MAC clears the optional MAC/UDP-port configuration;
   keep the saved identity, observed MAC and other user/observation fields, even
   for a previously WoL-only profile. Disable wake until a valid MAC is configured
   again, with the existing default UDP port. No schema or release-scope change.
3. **Domain and public-IP registration — RDAP / WHOIS:** one existing
   registration page with RDAP as default and WHOIS selected manually from
   the input-side dropdown. Switching retains input and makes no request;
   old results cannot represent the new protocol. No automatic fallback in
   either direction (maintainer-confirmed Task 183, 2026-10-27).
   Normalize full hostnames with ICU IDNA and derive the registry-level
   domain from reviewed ICANN Public Suffix rules, keeping PRIVATE hosting
   boundaries distinct and showing the actual query when converted. RDAP
   supports eligible public IPv4/IPv6 via IANA longest-prefix Bootstrap;
   WHOIS supports domains via reviewed registry TCP 43 endpoints and public
   IPv4/IPv6 via `whois.iana.org` and bounded official RIR referrals
   (maintainer-confirmed Task 184, 2026-10-27). Task 186 (2026-10-28) confirms
   direct user-initiated Query with no blocking confirmation or pre-query
   conversion hint. Existing Privacy & Data remains available; protocol-specific
   external-service/plaintext disclosure is in query details. Actual target is
   shown in the result.
   IANA upstream allocations remain distinct from final RIR
   records. Trusted service-hostname Fake-IP mappings use the captured system
   network/proxy route; HTTPS still validates the original hostname. Mapping
   addresses are not server identity or acceptable user registration-IP inputs.
   TCP 43 can still be blocked by the current network/proxy. Task 184 Android 12
   acceptance passed normal-Wi-Fi WHOIS IPv4/IPv6 and four bounded OpenClash
   domain/IP RDAP/WHOIS paths; see [current B3 evidence](V0.10_STAGE_B3_IMPLEMENTATION.md#task-184--public-ip-whois-and-system-route-compatibility).
   Task 185 extends official WHOIS TLD discovery and structured domain/IP
   records, including ARIN multiple matches, with compact bilingual results
   and explicit raw-response copy. This remains the existing registration tool;
   overall maintainer acceptance is now confirmed by Task 197; the earlier
   Task 184 transport QA alone did not imply that acceptance.
   Android 13/16 are Not Tested. No ASN/GeoIP/ownership
   inference, new page, result History or background lookup. Explain hidden/missing,
   rate-limited and unsupported fields and distinguish domain
   registration from DNS availability/connectivity. Review lookup
   recipient visibility, redirects, timeout, cancellation, resource
   use, user disclosures, dependencies, privacy policy and Play
   Data Safety before release. Do not claim universal coverage.
4. **Website / TLS diagnostic exports:** localized read-only Copy,
   TXT/Markdown, and appropriately redacted PDF/share from existing
   Website Diagnostics and SSL/TLS live observations and versioned
   History snapshots. Preserve staged evidence, security/privacy
   redaction and exactly zero network probes during History replay;
   do not collapse incomparable proxy/VPN/direct paths into one claim.
5. **Consistency:** improve terminology, explanatory failures and
   accessible bilingual UI across these flows without changing every
   tool's persistence schema or rewriting the analyzer wholesale.

**Acceptance rule:** A/B are approved goals, but if a feature is not
demonstrably safe, accurate and compatible, pause that feature and
request explicit deferral/scope adjustment rather than inventing
capability or silently weakening user-visible commitments.

### Deferred recognition candidate — Task 192

Maintainer-approved Option B — **2026-10-29**: dedicated ESP32/ESP8266 and
ESPHome smart-device recognition enhancements are **deferred beyond v0.10.0**
and are no longer a Must Have or a missing-delivery blocker for this version.
Retain this work as a future candidate with **target version TBD**; it does not
automatically enter the next version and requires renewed maintainer confirmation
before scheduling. The reason is to control v0.10.0 scope and prioritize existing
feature quality, overall compatibility and version acceptance.

The deferral is limited to that dedicated enhancement. Existing LAN scanning and
host discovery, general recognition and its Confirmed/Possible/Unknown assessment,
NBSTAT hostnames, SSH service identification, UPnP and other actually observed
clues remain. Preserve existing partial ESP-related evidence, device details,
Favorites, Notes, WoL, identity protection and recognition provenance; partial
clues are not completion of unimplemented dedicated ESPHome capability.
Other approved v0.10.0 features and other smart-device protocol commitments are
not broadly deferred or removed. Privacy review, compatibility acceptance, signed
upgrade and final-artifact gates remain required; this scope decision does not
approve Stage D, an RC or release. See [the Task 192 decision](DECISIONS.md#decision-defer-dedicated-esp32esp8266-and-esphome-recognition).

### Stage C — optional gated research, not current Must Have

The maintainer approved investigating these topics, **not automatic
runtime implementation or an unconditional v0.10.0 promise**.
A proven, separately accepted proposal may join v0.10.0, otherwise defer:

- **Speed Test:** investigate limited user-initiated LAN iPerf3 throughput
  against a controlled server with explicit traffic/time limits, stop
  support, and real-device repeatability. Public cloud speed tests,
  remote infrastructure and ISP bandwidth guarantees are excluded.
- **Tailscale / trusted VPN:** explore explicit, authorized remote
  host/port checks when Android's actual VPN routing permits them.
  No unqualified removal of VPN safeguards, blanket 100.64.0.0/10
  scan, Internet-wide probing or automatic bypass of network binding.
- **Additional language:** choose a specific locale and verify a
  complete navigation, error, tool, History and reporting experience
  before including it; EN/zh remain the confirmed baseline.

**URL screenshots are excluded.** The approved response is structured,
exportable Website Diagnostics evidence, not webpage rendering,
WebView capture or a generic screenshot utility.

### Stage D — mandatory quality and release gate

These are version-level gates. Routine task automation and the maintainer's
version acceptance follow the [current testing policy](#development-testing-and-version-acceptance).

- Run complete relevant JVM tests, lint, builds, instrumentation,
  deterministic LAN/identity and export fixtures, permission denial,
  restoration, cancellation and network-change regressions.
- Validate Android 12 (minSdk 31), Android 13 and Android 16 using
  available real devices/emulators while distinguishing their evidence.
  Cover English/Chinese/system language, small displays, large type,
  accessibility, dark/light mode, VPN/proxy, Wi-Fi permission and
  offline/restricted states.
- Keep `com.networktoolbox`, existing signing identity and upgrade
  continuity. Signed in-place upgrade from v0.9.1 must preserve
  History, saved device identities, Favorites, names/types, Notes,
  WOL settings, language and report snapshots; no user data wipe.
- Reaudit dependencies, permissions, query endpoints and handling of
  potentially identifying domain/IP/URL/device data. Prior Google AI
  or support guidance is not complete Data Safety certification.
- Freeze an exact signed RC for full representative regression;
  a subsequent runtime/resource/manifest/dependency/native change
  requires a new RC. VersionName/versionCode, AAB upload, Alpha
  update, GitHub Release and Production submission need separately
  authorized release actions, with truthful verified test records.
- Continue existing v0.9.1 Closed Testing - Alpha and Google Play
  production-access requirements independently. Do not alter
  current price, signing, group, promo campaign, release artifact
  or Play Console settings as part of this planning decision.

### Accepted version milestone — Task 197 / 2026-10-30

- The maintainer explicitly confirms overall v0.10.0 acceptance. This closes the
  version-acceptance prerequisite, not the separate authorization for Git or
  release actions, and does not change the original functional scope.
- Task 195's Android 12 language-switch ANR was reproduced and minimally fixed
  by disposing the language dialog before locale-triggered Activity recreation.
  Follow-up: 36 instrumentation passes, 2 explicit skips; 16 real language
  transitions and 96 valid focus samples. Earlier QA evidence remains historical.
- Task 196 exact release APK: `com.networktoolbox`, `0.10.0`, versionCode `12`,
  minSdk `31`, targetSdk `36`; SHA-256
  `478ED02CFB216C56C999B4848D5BAA4712C19F9F50A77F423F95EF23E949C509`.
  Original signing identity is retained. JVM gates (3,158 variant results), lint
  and release build passed. No new runtime changes are introduced by Task 197.
- Representative technical RC evidence: Sony XQ-AT72 / Android 12. Under explicit
  subsequent maintainer authorization, the actual Play-origin v0.9.1 installation
  was upgraded via ADB without uninstall/data clearing; History, Favorite,
  name/type/Notes, WoL, language and old-report reading were retained. This was
  not an isolated-device or Play-delivered RC update. Minimal RC regression
  supplements Task 195 QA; it is not a new exhaustive exact-RC multi-device run.
- Android 13/16 are **Not Tested for Task 195/196 RC acceptance**. Do not infer
  additional tested versions from overall maintainer confirmation or relabel
  earlier development checks as exact-artifact acceptance.
- `DISCLOSURE-010` remains open. Task 193 is an evidence audit; Task 194 bilingual
  policy and Data Safety materials are unapproved local drafts, not deployed
  policy or confirmed Console answers. Technical acceptance is not compliance
  approval. Dedicated ESP work remains deferred, not falsely marked tested.
- v0.10.0 AAB preparation/Upload Key signing, release notes and channel-specific
  publication checks remain subsequent work. Preserve the accepted APK bytes;
  any runtime change requires a new candidate and relevant validation.
- No commit, push, merge/rebase, Tag, GitHub Release, Play upload/publication or
  privacy deployment is authorized here. Existing v0.9.1 release artifacts and
  channel state remain unchanged. Local evidence: `build/task195/`,
  `build/task196/`, and `build/task197/TASK197_RELEASE_PREPARATION_REPORT.md`.

### Out of scope and governance

No full SSH/Telnet/SFTP client, account, ads, cloud upload, cloud
AI/automatic repair, mass Internet scanning, unbounded background
monitoring, new unrelated utilities, unsupported RF ranking or
website/browser screenshot feature. Any material scope or version
change needs maintainer approval and an update here; consequential
decisions must also be logged in [DECISIONS.md](DECISIONS.md).
Earlier [candidate research](research/LINKBEACON_NEXT_VERSION_CANDIDATES.md)
is an as-of-research record, not a second authoritative roadmap.

### Stage B1 direction clarification — 2026-10-24 / Task 146

Scope follow-up — Task 192 / 2026-10-29: the historical smart-home direction
below is subject to the [dedicated ESP deferral](#deferred-recognition-candidate--task-192).
General recognition and existing evidence remain; dedicated ESPHome service-catalog
expansion is a future candidate, not a remaining v0.10.0 Must Have. The original
architecture and protocol-specific approval gates below are otherwise unchanged.

Within the approved device-recognition enhancement, prioritize effective automatic
names for common computers, phones and tablets alongside the existing smart-home
work. Distinguish discovery, automatic names, device category, brand and model/OS;
one field does not establish the others. User-assigned names and types retain
their existing priority, and names or service announcements never create a
discovered/online device or become new identity-matching keys.

The accepted architectural direction is an **independent bounded pipeline C**,
starting with **C0 design**: display an IP as soon as existing host-discovery
rules admit it, and progressively merge names and supplementary evidence from
separately bounded per-host work. Name work must not occupy discovery workers.
Preserve the original address-completion History freeze point and user-profile /
Last Seen ownership. Keep the existing shared mDNS/SSDP start timing, windows and
service catalog as C0's initial boundary.

Current-network compliant DNS PTR, reverse mDNS PTR for discovered addresses and
conditional NBSTAT are **independent validation candidates**, not implemented
features or approved default-on protocols. Measure each source's real incremental
benefit before choosing its default scope. Earlier shared-service windows (C1)
and ESPHome service-catalog expansion retain separate implementation, resource,
privacy and device-acceptance gates. This clarification changes no unrelated
Stage B/C roadmap or v0.9.1/Google Play state.

B1.1's existing-evidence mapper and presentation are locally implemented and
reviewed at `2ef2a38`; their fixture gates do not establish real terminal coverage.
The older Stage B preparation statements above are dated checkpoints, not claims
that these later local B1.1 commits are absent. Task 146 authorizes documentation,
source audit and [C0 design](V0.10_STAGE_B1_PROGRESSIVE_DISCOVERY_DESIGN.md) only;
C0 implementation and new-source default activation require further review.

