CREATE TABLE IF NOT EXISTS ucp_business_member_branch (
    business_member_id VARCHAR(36) NOT NULL REFERENCES ucp_business_member(id) ON DELETE CASCADE,
    branch_id VARCHAR(36) NOT NULL REFERENCES ucp_branch(id) ON DELETE CASCADE,
    PRIMARY KEY (business_member_id, branch_id)
);

CREATE INDEX IF NOT EXISTS idx_ucp_business_member_branch_branch
    ON ucp_business_member_branch(branch_id);
