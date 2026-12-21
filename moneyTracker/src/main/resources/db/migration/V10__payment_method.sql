-- How a transaction was paid: UPI, CARD, BANK_TRANSFER, CASH, AUTOPAY or OTHER.
-- Parsers set it when the statement says (slice prints "UPI" / "Card");
-- otherwise it is inferred from the narration, as below for existing rows.
ALTER TABLE transactions ADD COLUMN payment_method VARCHAR(16);

UPDATE transactions SET payment_method = CASE
    WHEN description ~* '\mupi\M' THEN 'UPI'
    WHEN description ~* '\m(neft|imps|rtgs)\M' THEN 'BANK_TRANSFER'
    WHEN description ~* '\m(atm|atw|nwd|cash withdrawal|cash wdl)\M' THEN 'CASH'
    WHEN description ~* '\m(nach|ach|ecs|autopay|auto debit|standing instruction)\M' THEN 'AUTOPAY'
    WHEN credit_card_id IS NOT NULL THEN 'CARD'
    WHEN description ~* '\m(pos|debit card|card)\M' THEN 'CARD'
    ELSE 'OTHER'
END;
