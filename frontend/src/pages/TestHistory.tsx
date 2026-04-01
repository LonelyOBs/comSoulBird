import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Table, Card, Tag, Button, Space, message, Spin, Popconfirm, Tooltip } from 'antd'
import { EyeOutlined, DeleteOutlined, ReloadOutlined, FileTextOutlined } from '@ant-design/icons'
import dayjs from 'dayjs'
import { performanceTestApi, PerformanceReport } from '../services/api'

export default function TestHistory() {
  const navigate = useNavigate()
  const [reports, setReports] = useState([])
  const [loading, setLoading] = useState(true)
  const [deleting, setDeleting] = useState(null)

  useEffect(() => {
    loadReports()
  }, [])

  const loadReports = async () => {
    try {
      setLoading(true)
      const response = await performanceTestApi.getAllReports()
      setReports(response.data)
    } catch (error) {
      message.error('加载历史报告失败')
      console.error('Load reports error:', error)
    } finally {
      setLoading(false)
    }
  }

  const handleDelete = async (testUuid, testName) => {
    try {
      setDeleting(testUuid)
      await performanceTestApi.deleteReport(testUuid)
      message.success(`报告 "${testName}" 已删除`)
      loadReports()
    } catch (error) {
      message.error('删除报告失败')
      console.error('Delete report error:', error)
    } finally {
      setDeleting(null)
    }
  }

  const getErrorRateColor = (rate) => {
    if (rate === 0) return 'success'
    if (rate < 5) return 'warning'
    return 'error'
  }

  const columns = [
    {
      title: '测试名称',
      dataIndex: 'testName',
      key: 'testName',
      width: 200,
      fixed: 'left',
      render: (_, record) => {
        let testName = '未命名测试'
        try {
          const config = JSON.parse(record.testConfig)
          testName = config.testName || '未命名测试'
        } catch {}
        return (
          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <FileTextOutlined style={{ color: '#1890ff' }} />
            <span style={{ fontWeight: 500 }}>
              {testName}
            </span>
          </div>
        )
      },
    },
    {
      title: '测试UUID',
      dataIndex: 'testUuid',
      key: 'testUuid',
      width: 200,
      ellipsis: true,
      render: (uuid) => (
        <Tooltip title={uuid}>
          <code style={{ fontSize: '12px', color: '#666' }}>
            {uuid.substring(0, 12)}...
          </code>
        </Tooltip>
      ),
    },
    {
      title: 'TPS',
      dataIndex: 'avgTps',
      key: 'avgTps',
      width: 100,
      sorter: (a, b) => a.avgTps - b.avgTps,
      render: (tps) => (
        <span style={{ fontWeight: 600, color: '#3f8600' }}>
          {tps.toFixed(2)}
        </span>
      ),
    },
    {
      title: '平均响应时间 (ms)',
      dataIndex: 'avgRt',
      key: 'avgRt',
      width: 150,
      sorter: (a, b) => a.avgRt - b.avgRt,
      render: (rt) => rt.toFixed(2),
    },
    {
      title: 'P90 (ms)',
      dataIndex: 'p90Rt',
      key: 'p90Rt',
      width: 100,
      render: (rt) => rt.toFixed(2),
    },
    {
      title: 'P95 (ms)',
      dataIndex: 'p95Rt',
      key: 'p95Rt',
      width: 100,
      render: (rt) => rt.toFixed(2),
    },
    {
      title: 'P99 (ms)',
      dataIndex: 'p99Rt',
      key: 'p99Rt',
      width: 100,
      render: (rt) => rt.toFixed(2),
    },
    {
      title: '错误率',
      dataIndex: 'errorRate',
      key: 'errorRate',
      width: 100,
      sorter: (a, b) => a.errorRate - b.errorRate,
      render: (rate) => (
        <Tag color={getErrorRateColor(rate)}>
          {rate.toFixed(2)}%
        </Tag>
      ),
    },
    {
      title: '总请求数',
      dataIndex: 'totalRequests',
      key: 'totalRequests',
      width: 100,
    },
    {
      title: '创建时间',
      dataIndex: 'createTime',
      key: 'createTime',
      width: 180,
      sorter: (a, b) => 
        new Date(a.createTime).getTime() - new Date(b.createTime).getTime(),
      defaultSortOrder: 'descend',
      render: (time) => dayjs(time).format('YYYY-MM-DD HH:mm:ss'),
    },
    {
      title: '操作',
      key: 'action',
      width: 150,
      fixed: 'right',
      render: (_, record) => {
        let testName = '未命名测试'
        try {
          const config = JSON.parse(record.testConfig)
          testName = config.testName || '未命名测试'
        } catch {}
        
        return (
          <Space size="small">
            <Button
              type="primary"
              size="small"
              icon={<EyeOutlined />}
              onClick={() => navigate(`/report/${record.testUuid}`)}
            >
              查看
            </Button>
            <Popconfirm
              title="确认删除"
              description={`确定要删除报告 "${testName}" 吗？此操作不可恢复。`}
              onConfirm={() => handleDelete(record.testUuid, testName)}
              okText="确认"
              cancelText="取消"
              okButtonProps={{ danger: true }}
            >
              <Button
                danger
                size="small"
                icon={<DeleteOutlined />}
                loading={deleting === record.testUuid}
              >
                删除
              </Button>
            </Popconfirm>
          </Space>
        )
      },
    },
  ]

  return (
    <div>
      <Card 
        title={
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <span>历史报告</span>
            <Button 
              icon={<ReloadOutlined />} 
              onClick={loadReports}
              loading={loading}
            >
              刷新
            </Button>
          </div>
        }
      >
        <Spin spinning={loading}>
          <Table
            columns={columns}
            dataSource={reports}
            rowKey="id"
            scroll={{ x: 1400 }}
            pagination={{
              pageSize: 10,
              showSizeChanger: true,
              showQuickJumper: true,
              showTotal: (total) => `共 ${total} 条记录`,
            }}
          />
        </Spin>
      </Card>
    </div>
  )
}
