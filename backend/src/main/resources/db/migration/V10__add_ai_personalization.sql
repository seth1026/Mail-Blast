ALTER TABLE templates 
ADD COLUMN use_ai BOOLEAN DEFAULT FALSE,
ADD COLUMN ai_prompt TEXT;

ALTER TABLE campaign_recipients
ADD COLUMN personalized_subject VARCHAR(255),
ADD COLUMN personalized_body TEXT;
