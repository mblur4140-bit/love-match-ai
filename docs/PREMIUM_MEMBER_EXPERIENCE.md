# LOVE MATCH AI — Premium Member Experience

## Product principle

Premium must feel like a meaningful extension of the relationship experience, not a sudden paywall or a collection of unexplained purchase buttons.

- Keep core assessments, basic results, basic compatibility viewing, and baseline matching opportunity free.
- Paid status must never affect match ranking, visibility priority, or another member's choice.
- Rewarded-ad unlocks remain distinct from paid products.
- When all paid services are disabled, do not expose the premium tab, premium home promotion, product names, prices, or teaser copy to members.
- When a product is enabled for preview but not ready for sale, label it clearly as "출시 준비 중"; do not imply it can be purchased or used.
- Never show an actionable purchase control until Google Play Billing and server-side purchase verification are complete.

## Premium landing experience

The member premium screen uses the shared LoveUi palette and typography, with:
- A warm editorial hero that explains the value in one sentence.
- A clear statement that basic experiences remain free.
- Category chips: analysis, growth, communication, shared experiences, and personal profile.
- Consistent product cards with a clear title, concise benefit statement, category, and launch status.
- Expandable details so members can inspect what is included without being overwhelmed.
- No false urgency, dark patterns, misleading crossed-out prices, or ambiguous recurring-billing copy.
- Price shown only when the service is marked ready for sale; otherwise show "출시 시 가격 안내".
- Terms, limits, renewal, cancellation, and refund information must be visible before any actual purchase.

## Service presentation map

| Service | Member-facing value | Required release checks |
|---|---|---|
| Professional report | Evidence-based strengths, friction points, and practical next steps | Report generation quality, rewarded-ad unlock, direct purchase entitlement, reread |
| Relationship growth coach | 7/30-day action plan | Personalized plan generation, progress persistence, safety boundaries |
| Conversation coach | Situation-specific wording and conflict guidance | Input privacy, non-coercive language, safe escalation guidance |
| Relationship journal | Mutual-consent shared check-ins and monthly reflection | Explicit consent from both members, revoke/export/delete controls |
| Date/activity planner | Shared-interest ideas within time and budget | Location permission only when needed, budget and availability caveats |
| Advanced filters | More precise discovery controls | Fairness review; no paid ranking or paid reach |
| Premium membership | Transparent bundle of eligible tools | Exact entitlement list, quotas, renewal/cancel/restore |
| Ad-free pass | Fewer ordinary ads | Rewarded ads remain separately optional; clear duration and expiry |
| Profile customization | Optional themes and decorations | Preview, ownership, restore, and no effect on ranking |

## Release checklist

Before switching any product to a real paid launch:
1. Implement the actual product experience end-to-end; a catalog card alone is not a service.
2. Configure Google Play product IDs and localized price data.
3. Verify purchase tokens on the server, acknowledge purchases, and support restore, refund, revocation, and subscription state changes.
4. Persist account-owned entitlements and make access idempotent across devices.
5. Present the exact price, billing period, renewal behavior, limits, cancellation route, and refund policy before purchase.
6. Test purchase success, cancellation, pending purchase, duplicate callback, expired subscription, refund, restore, and account switching.
7. Verify accessibility, small-screen layout, loading, empty, offline, and error states.
8. Keep all paid products disabled until the complete release checklist passes.

## Current implementation scope

The premium landing screen has been visually upgraded with the shared palette, category filters, expandable benefit cards, explicit free-feature boundaries, and clearer launch-state language. This is a presentation improvement only. It does not claim that Google Play billing or every premium product's backend experience is ready.
