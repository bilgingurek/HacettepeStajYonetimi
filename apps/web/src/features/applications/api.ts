// Thin API re-export for the applications feature
// All HTTP calls delegate to the existing service to avoid duplication
export {
  getInternshipDetails,
  getInternshipOverview,
  submitInternshipDocuments,
  openInternshipDocument,
  deleteInternshipDocument,
} from '../../services/internshipApplications';
