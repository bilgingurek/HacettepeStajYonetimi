import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { getEvaluations } from '../services/supervisorEvaluationApi';
import { useAuth } from '../../auth/useAuth';
import type { EvaluationStatus } from '../types';

export function SupervisorEvaluationListPage() {
  const [selectedStatus, setSelectedStatus] = useState<EvaluationStatus | undefined>();
  const [currentPage, setCurrentPage] = useState(0);
  const { token } = useAuth();

  const { 
    data: evaluationsData, 
    isLoading, 
    error, 
    refetch 
  } = useQuery({
    queryKey: ['supervisor-evaluations', selectedStatus, currentPage],
    queryFn: () => getEvaluations(token!, {
      status: selectedStatus,
      page: currentPage,
      size: 20
    }),
    enabled: !!token,
    staleTime: 30000,
  });

  const evaluations = evaluationsData?.content || [];
  const totalPages = evaluationsData?.totalPages || 0;

  const getStatusBadgeClass = (status: EvaluationStatus) => {
    switch (status) {
      case 'PENDING':
        return 'bg-yellow-100 text-yellow-800 border-yellow-200';
      case 'IN_REVIEW':
        return 'bg-blue-100 text-blue-800 border-blue-200';
      case 'APPROVED':
        return 'bg-green-100 text-green-800 border-green-200';
      case 'NEEDS_REVISION':
        return 'bg-orange-100 text-orange-800 border-orange-200';
      case 'REJECTED':
        return 'bg-red-100 text-red-800 border-red-200';
      default:
        return 'bg-gray-100 text-gray-800 border-gray-200';
    }
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  };

  if (error) {
    return (
      <div className="min-h-screen bg-bg px-page-padding-x py-page-padding-y">
        <div className="mx-auto max-w-7xl">
          <div className="rounded-card bg-surface p-card-padding shadow-card">
            <div className="text-center">
              <p className="text-text-primary">Failed to load evaluations</p>
              <button 
                onClick={() => refetch()}
                className="mt-4 rounded-control bg-blue-600 px-4 py-2 text-white hover:bg-blue-700"
              >
                Retry
              </button>
            </div>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-bg px-page-padding-x py-page-padding-y">
      <div className="mx-auto max-w-7xl">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-text-primary">Internship Evaluations</h1>
          <p className="mt-2 text-text-secondary">
            Review and evaluate submitted internship applications
          </p>
        </div>

        {/* Status Filter Tabs */}
        <div className="mb-6">
          <div className="border-b border-border">
            <nav className="-mb-px flex space-x-8">
              {[
                { label: 'All', value: undefined },
                { label: 'Pending', value: 'PENDING' as EvaluationStatus },
                { label: 'In Review', value: 'IN_REVIEW' as EvaluationStatus },
                { label: 'Approved', value: 'APPROVED' as EvaluationStatus },
                { label: 'Needs Revision', value: 'NEEDS_REVISION' as EvaluationStatus },
                { label: 'Rejected', value: 'REJECTED' as EvaluationStatus },
              ].map(({ label, value }) => (
                <button
                  key={label}
                  onClick={() => {
                    setSelectedStatus(value);
                    setCurrentPage(0);
                  }}
                  className={`border-b-2 py-2 px-1 text-sm font-medium ${
                    selectedStatus === value
                      ? 'border-blue-500 text-blue-600'
                      : 'border-transparent text-text-secondary hover:border-gray-300 hover:text-text-primary'
                  }`}
                >
                  {label}
                </button>
              ))}
            </nav>
          </div>
        </div>

        {/* Evaluations List */}
        <div className="rounded-card bg-surface shadow-card">
          {isLoading ? (
            <div className="p-card-padding">
              <div className="flex items-center justify-center py-12">
                <div className="h-8 w-8 animate-spin rounded-full border-4 border-blue-600 border-t-transparent"></div>
                <span className="ml-3 text-text-secondary">Loading evaluations...</span>
              </div>
            </div>
          ) : evaluations.length === 0 ? (
            <div className="p-card-padding">
              <div className="text-center py-12">
                <p className="text-text-secondary">No evaluations found</p>
                {selectedStatus && (
                  <button
                    onClick={() => setSelectedStatus(undefined)}
                    className="mt-2 text-blue-600 hover:text-blue-500"
                  >
                    Clear filter
                  </button>
                )}
              </div>
            </div>
          ) : (
            <>
              <div className="overflow-x-auto">
                <table className="w-full">
                  <thead>
                    <tr className="border-b border-border">
                      <th className="px-6 py-3 text-left text-sm font-medium text-text-secondary">Student</th>
                      <th className="px-6 py-3 text-left text-sm font-medium text-text-secondary">Internship</th>
                      <th className="px-6 py-3 text-left text-sm font-medium text-text-secondary">Company</th>
                      <th className="px-6 py-3 text-left text-sm font-medium text-text-secondary">Period</th>
                      <th className="px-6 py-3 text-left text-sm font-medium text-text-secondary">Status</th>
                      <th className="px-6 py-3 text-left text-sm font-medium text-text-secondary">Submitted</th>
                      <th className="px-6 py-3 text-left text-sm font-medium text-text-secondary">Action</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-border">
                    {evaluations.map((evaluation) => (
                      <tr key={evaluation.evaluationId} className="hover:bg-gray-50">
                        <td className="px-6 py-4">
                          <div>
                            <div className="font-medium text-text-primary">{evaluation.studentName}</div>
                            <div className="text-sm text-text-secondary">{evaluation.studentNumber}</div>
                          </div>
                        </td>
                        <td className="px-6 py-4">
                          <div className="font-medium text-text-primary">{evaluation.internshipTitle}</div>
                        </td>
                        <td className="px-6 py-4">
                          <div className="text-text-primary">{evaluation.companyName}</div>
                        </td>
                        <td className="px-6 py-4">
                          <div className="text-sm text-text-secondary">
                            {formatDate(evaluation.internshipStartDate)} - {formatDate(evaluation.internshipEndDate)}
                          </div>
                        </td>
                        <td className="px-6 py-4">
                          <span className={`inline-flex items-center px-2.5 py-0.5 rounded-badge text-xs font-medium border ${getStatusBadgeClass(evaluation.evaluationStatus)}`}>
                            {evaluation.evaluationStatus.replace('_', ' ')}
                          </span>
                        </td>
                        <td className="px-6 py-4">
                          <div className="text-sm text-text-secondary">
                            {evaluation.submissionDate ? formatDate(evaluation.submissionDate) : '-'}
                          </div>
                        </td>
                        <td className="px-6 py-4">
                          <Link
                            to={`/supervisor/evaluations/${evaluation.internshipId}`}
                            className="inline-flex items-center px-3 py-2 border border-transparent text-sm font-medium rounded-control text-blue-600 bg-blue-50 hover:bg-blue-100 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
                          >
                            {evaluation.isSubmitted ? 'View' : 'Evaluate'}
                          </Link>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              {/* Pagination */}
              {totalPages > 1 && (
                <div className="px-6 py-4 border-t border-border">
                  <div className="flex items-center justify-between">
                    <div className="text-sm text-text-secondary">
                      Page {currentPage + 1} of {totalPages}
                    </div>
                    <div className="flex gap-2">
                      <button
                        onClick={() => setCurrentPage(prev => Math.max(0, prev - 1))}
                        disabled={currentPage === 0}
                        className="px-3 py-1 text-sm border border-border rounded-control disabled:opacity-50 disabled:cursor-not-allowed hover:bg-gray-50"
                      >
                        Previous
                      </button>
                      <button
                        onClick={() => setCurrentPage(prev => Math.min(totalPages - 1, prev + 1))}
                        disabled={currentPage === totalPages - 1}
                        className="px-3 py-1 text-sm border border-border rounded-control disabled:opacity-50 disabled:cursor-not-allowed hover:bg-gray-50"
                      >
                        Next
                      </button>
                    </div>
                  </div>
                </div>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
}