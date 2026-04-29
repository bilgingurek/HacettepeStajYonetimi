// Types for the Rule Engine feature

export interface RuleConfig {
  id: number;
  ruleCode: string;
  parameterKey: string;
  parameterValue: string;
  valueType: 'STRING' | 'INT' | 'BOOL' | 'DATE';
  enabled: boolean;
  scopeType: 'GLOBAL' | 'PERIOD';
  academicPeriodId: number | null;
  updatedAt: string | null;
  updatedBy: string | null;
}

export interface UpdateRuleConfigRequest {
  parameterValue: string;
  enabled: boolean;
}

export interface RuleResultItem {
  ruleCode: string;
  ruleName: string;
  phase: 'APPLICATION' | 'DOCUMENT_SUBMISSION' | 'FINAL_EVALUATION';
  status: 'PASSED' | 'FAILED' | 'SKIPPED' | 'ERROR';
  severity: 'BLOCKING' | 'WARNING' | 'INFO';
  message: string;
}

export interface RuleEvaluationSummary {
  phase: string;
  results: RuleResultItem[];
  hasBlockingFailure: boolean;
  hasWarnings: boolean;
}

// Grouped structure for the UI — rules grouped by ruleCode
export interface RuleGroup {
  ruleCode: string;
  params: RuleConfig[];
}
