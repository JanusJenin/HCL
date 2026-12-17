# AI Usage - Day 23

| Task | Prompt | Verification |
|---|---|---|
| Stream grouping | Group completed orders by category and sum the amount. | Checked filter-before-grouping; Books = 150.00, Electronics = 200.00. |
| Count | Count completed orders. | Expected count is 2. |
| SQL report | Calculate category revenue using GROUP BY. | Compared SQL totals with the sample Java data. |

## Review checklist
- Verify input data and expected output manually.
- Check that streams do not modify external variables.
- Verify JOIN conditions and aggregation columns.
- Test SQL against a small known dataset.
- Never paste passwords, secrets or personal data into AI prompts.

## Correction note
Only completed orders are included in the revenue and average reports. Including pending orders would change the result; the filter must match the requirement.
