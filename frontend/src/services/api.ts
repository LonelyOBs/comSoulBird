import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
})

export interface HttpRequestConfig {
  url: string
  method: string
  headers?: Record<string, string>
  body?: string
  connectTimeout: number
  responseTimeout: number
}

export interface ConcurrencyConfig {
  threadCount: number
  rampUpSeconds: number
  loopCount: number
  instantStart: boolean
}

export interface PerformanceTestConfig {
  testName: string
  httpRequest: HttpRequestConfig
  concurrency: ConcurrencyConfig
  prometheusUrl?: string
}

export interface TestStatus {
  running: boolean
  progress: string
  completedRequests: number
  totalRequests: number
}

export interface PerformanceReport {
  id: number
  testUuid: string
  testConfig: string
  avgTps: number
  avgRt: number
  p90Rt: number
  p95Rt: number
  p99Rt: number
  errorRate: number
  totalRequests: number
  errorRequests: number
  createTime: string
  reportContent?: string
}

export const performanceTestApi = {
  startTest: (config: PerformanceTestConfig) => {
    return api.post<{ testUuid: string; message: string }>('/tests', config)
  },

  getTestStatus: (testUuid: string) => {
    return api.get<TestStatus>(`/tests/${testUuid}/status`)
  },

  getReport: (testUuid: string) => {
    return api.get<PerformanceReport>(`/tests/${testUuid}/report`)
  },

  getMarkdownReport: (testUuid: string) => {
    return api.get<string>(`/tests/${testUuid}/report/markdown`, {
      responseType: 'text',
    })
  },

  getAllReports: () => {
    return api.get<PerformanceReport[]>('/tests')
  },

  deleteReport: (testUuid: string) => {
    return api.delete<{ success: boolean; message: string }>(`/tests/${testUuid}`)
  },
}

export default api
