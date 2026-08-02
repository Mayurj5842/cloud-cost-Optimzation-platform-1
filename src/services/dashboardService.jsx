import API from '../api/axiosConfig';

/**
 * Dashboard Service - React/Axios layer for fetching cloud cost data from backend.
 * 
 * All data is fetched from REST APIs (no hardcoded data or localStorage).
 * These methods can be easily extended with real AWS SDK data without changing
 * the API contracts or frontend components.
 */

/**
 * Fetch complete dashboard summary for the first AWS account.
 * Aggregates account info, services, costs, recommendations, and alerts.
 * 
 * @returns Promise<DashboardSummary> - Complete dashboard data
 */
export const fetchDashboard = async () => {
  try {
    const response = await API.get('/dashboard');
    return response.data;
  } catch (error) {
    console.error('Error fetching dashboard:', error);
    throw error;
  }
};

/**
 * Fetch dashboard summary for a specific AWS account.
 * 
 * @param accountId - The AWS account ID
 * @returns Promise<DashboardSummary> - Dashboard data for the account
 */
export const fetchDashboardByAccountId = async (accountId) => {
  try {
    const response = await API.get(`/dashboard/account/${accountId}`);
    return response.data;
  } catch (error) {
    console.error(`Error fetching dashboard for account ${accountId}:`, error);
    throw error;
  }
};

/**
 * Fetch all cloud services (EC2, S3, RDS, Lambda, etc.) for an account.
 * 
 * @param accountId - The AWS account ID
 * @returns Promise<CloudService[]> - List of services with costs and resource counts
 */
export const fetchCloudServices = async (accountId) => {
  try {
    const response = await API.get(`/dashboard/services/${accountId}`);
    return response.data;
  } catch (error) {
    console.error(`Error fetching services for account ${accountId}:`, error);
    throw error;
  }
};

/**
 * Fetch monthly cost history (last 12 months) for trend analysis.
 * 
 * @param accountId - The AWS account ID
 * @returns Promise<MonthlyCost[]> - Array of monthly costs ordered by month descending
 */
export const fetchCostHistory = async (accountId) => {
  try {
    const response = await API.get(`/dashboard/cost-history/${accountId}`);
    return response.data;
  } catch (error) {
    console.error(`Error fetching cost history for account ${accountId}:`, error);
    throw error;
  }
};

/**
 * Fetch AI-generated cost optimization recommendations.
 * 
 * @param accountId - The AWS account ID
 * @returns Promise<Recommendation[]> - List of ordered by priority (HIGH, MEDIUM, LOW)
 */
export const fetchRecommendations = async (accountId) => {
  try {
    const response = await API.get(`/dashboard/recommendations/${accountId}`);
    return response.data;
  } catch (error) {
    console.error(`Error fetching recommendations for account ${accountId}:`, error);
    throw error;
  }
};

/**
 * Fetch active budget alerts and anomalies.
 * 
 * @param accountId - The AWS account ID
 * @returns Promise<Alert[]> - List of active budget alerts
 */
export const fetchBudgetAlerts = async (accountId) => {
  try {
    const response = await API.get(`/dashboard/alerts/${accountId}`);
    return response.data;
  } catch (error) {
    console.error(`Error fetching alerts for account ${accountId}:`, error);
    throw error;
  }
};

export default {
  fetchDashboard,
  fetchDashboardByAccountId,
  fetchCloudServices,
  fetchCostHistory,
  fetchRecommendations,
  fetchBudgetAlerts,
};
