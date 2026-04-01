import { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { Card, Button, Spin, message, Row, Col, Statistic, Space, Divider } from 'antd'
import { 
  ArrowLeftOutlined, 
  DownloadOutlined, 
  FileTextOutlined,
  ThunderboltOutlined,
  ClockCircleOutlined,
  CheckCircleOutlined,
  ExclamationCircleOutlined
} from '@ant-design/icons'
import ReactMarkdown from 'react-markdown'
import { performanceTestApi } from '../services/api'

export default function ReportDetail() {
  const { testUuid } = useParams<{ testUuid: string }>()
  const navigate = useNavigate()
  const [loading, setLoading] = useState(true)
  const [markdownContent, setMarkdownContent] = useState<string>('')
  const [report, setReport] = useState<any>(null)

  useEffect(() => {
    if (testUuid) {
      loadReport(testUuid)
    }
  }, [testUuid])

  const loadReport = async (uuid: string) => {
    try {
      setLoading(true)
      const [reportResponse, markdownResponse] = await Promise.all([
        performanceTestApi.getReport(uuid),
        performanceTestApi.getMarkdownReport(uuid),
      ])
      setReport(reportResponse.data)
      setMarkdownContent(markdownResponse.data)
    } catch (error) {
      message.error('加载报告失败')
      console.error('Load report error:', error)
    } finally {
      setLoading(false)
    }
  }

  const handleDownload = () => {
    if (markdownContent) {
      const blob = new Blob([markdownContent], { type: 'text/markdown;charset=utf-8' })
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `performance-report-${testUuid}.md`
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      URL.revokeObjectURL(url)
      message.success('报告下载成功')
    }
  }

  return (
    <div>
      <Space style={{ marginBottom: 24 }}>
        <Button
          type="default"
          icon={<ArrowLeftOutlined />}
          onClick={() => navigate('/history')}
        >
          返回历史报告
        </Button>
        {markdownContent && (
          <Button
            type="primary"
            icon={<DownloadOutlined />}
            onClick={handleDownload}
          >
            下载Markdown
          </Button>
        )}
      </Space>

      {report && (
        <div>
          <Card 
            title={
              <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
                <FileTextOutlined style={{ fontSize: 20, color: '#1890ff' }} />
                <span>性能指标概览</span>
              </div>
            } 
            style={{ marginBottom: 24 }}
          >
            <Row gutter={[16, 16]}>
              <Col span={6}>
                <Statistic
                  title="平均TPS"
                  value={report.avgTps}
                  precision={2}
                  valueStyle={{ color: '#3f8600' }}
                  prefix={<ThunderboltOutlined />}
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="平均响应时间"
                  value={report.avgRt}
                  precision={2}
                  suffix="ms"
                  prefix={<ClockCircleOutlined />}
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="P90响应时间"
                  value={report.p90Rt}
                  precision={2}
                  suffix="ms"
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="P95响应时间"
                  value={report.p95Rt}
                  precision={2}
                  suffix="ms"
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="P99响应时间"
                  value={report.p99Rt}
                  precision={2}
                  suffix="ms"
                />
              </Col>
              <Col span={6}>
                <Statistic
                  title="错误率"
                  value={report.errorRate}
                  precision={2}
                  suffix="%"
                  valueStyle={{ color: report.errorRate > 5 ? '#cf1322' : '#3f8600' }}
                  prefix={report.errorRate === 0 ? <CheckCircleOutlined /> : <ExclamationCircleOutlined />}
                />
              </Col>
              <Col span={6}>
                <Statistic 
                  title="总请求数" 
                  value={report.totalRequests}
                  prefix={<CheckCircleOutlined />}
                />
              </Col>
              <Col span={6}>
                <Statistic 
                  title="错误请求数" 
                  value={report.errorRequests}
                  valueStyle={{ color: report.errorRequests > 0 ? '#cf1322' : undefined }}
                  prefix={report.errorRequests > 0 ? <ExclamationCircleOutlined /> : <CheckCircleOutlined />}
                />
              </Col>
            </Row>
            <Divider style={{ margin: '24px 0' }} />
            <Row gutter={[16, 16]}>
              <Col span={8}>
                <div style={{ textAlign: 'center', padding: '16px', background: '#f5f5f5', borderRadius: 8 }}>
                  <div style={{ fontSize: 12, color: '#666', marginBottom: 8 }}>测试UUID</div>
                  <div style={{ fontFamily: 'monospace', fontSize: 13, color: '#333' }}>
                    {report.testUuid}
                  </div>
                </div>
              </Col>
            </Row>
          </Card>
        </div>
      )}

      <Card 
        title={
          <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
            <FileTextOutlined style={{ fontSize: 20, color: '#1890ff' }} />
            <span>详细报告</span>
          </div>
        }
      >
        <Spin spinning={loading}>
          {markdownContent && (
            <div 
              className="markdown-body"
              style={{
                padding: '24px',
                background: '#fafafa',
                borderRadius: 8,
              }}
            >
              <ReactMarkdown>{markdownContent}</ReactMarkdown>
            </div>
          )}
        </Spin>
      </Card>
    </div>
  )
}
