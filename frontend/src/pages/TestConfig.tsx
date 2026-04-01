import React, { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import {
  Form,
  Input,
  InputNumber,
  Select,
  Switch,
  Button,
  Card,
  Row,
  Col,
  message,
  Modal,
  Progress,
} from 'antd'
import { PlayCircleOutlined } from '@ant-design/icons'
import { performanceTestApi, PerformanceTestConfig } from '../services/api'

const { Option } = Select

export default function TestConfig() {
  const [form] = Form.useForm()
  const navigate = useNavigate()
  const [loading, setLoading] = useState(false)
  const [testStatusModalVisible, setTestStatusModalVisible] = useState(false)
  const [currentTestUuid, setCurrentTestUuid] = useState('')
  const [testStatus, setTestStatus] = useState(null)
  const [pollingInterval, setPollingInterval] = useState(null)

  const initialValues = {
    testName: '前端完整流程测试',
    url: 'http://localhost:8081/api/hello',
    method: 'GET',
    headers: '',
    body: '',
    connectTimeout: 5000,
    responseTimeout: 10000,
    threadCount: 10,
    loopCount: 3,
    rampUpSeconds: 2,
    instantStart: false,
    prometheusUrl: '',
  }

  const handleStartTest = async (values) => {
    setLoading(true)
    try {
      const config = {
        testName: values.testName,
        httpRequest: {
          url: values.url,
          method: values.method,
          headers: values.headers ? JSON.parse(values.headers) : {},
          body: values.body,
          connectTimeout: values.connectTimeout,
          responseTimeout: values.responseTimeout,
        },
        concurrency: {
          threadCount: values.threadCount,
          rampUpSeconds: values.rampUpSeconds,
          loopCount: values.loopCount,
          instantStart: values.instantStart,
        },
        prometheusUrl: values.prometheusUrl,
      }

      const response = await performanceTestApi.startTest(config)
      const testUuid = response.data.testUuid

      setCurrentTestUuid(testUuid)
      setTestStatusModalVisible(true)
      startPolling(testUuid)
      message.success('压测任务已启动')
    } catch (error) {
      message.error('启动压测失败: ' + (error.response?.data?.error || error.message))
    } finally {
      setLoading(false)
    }
  }

  const startPolling = (testUuid) => {
    const interval = window.setInterval(async () => {
      try {
        const response = await performanceTestApi.getTestStatus(testUuid)
        setTestStatus(response.data)

        if (!response.data.running) {
          stopPolling()
          setTimeout(() => {
            setTestStatusModalVisible(false)
            navigate(`/report/${testUuid}`)
          }, 2000)
        }
      } catch (error) {
        console.error('Polling error:', error)
      }
    }, 1000)
    setPollingInterval(interval)
  }

  const stopPolling = () => {
    if (pollingInterval) {
      clearInterval(pollingInterval)
      setPollingInterval(null)
    }
  }

  const handleCloseModal = () => {
    stopPolling()
    setTestStatusModalVisible(false)
  }

  const percent = testStatus ? Math.round((testStatus.completedRequests / testStatus.totalRequests) * 100) : 0

  return (
    <div>
      <Card title="压测配置">
        <Form
          form={form}
          layout="vertical"
          initialValues={initialValues}
          onFinish={handleStartTest}
        >
          <Card title="基本配置" size="small" style={{ marginBottom: 16 }}>
            <Row gutter={16}>
              <Col span={24}>
                <Form.Item
                  name="testName"
                  label="测试名称"
                  rules={[{ required: true, message: '请输入测试名称' }]}
                >
                  <Input placeholder="请输入测试名称" />
                </Form.Item>
              </Col>
            </Row>
          </Card>

          <Card title="HTTP请求" size="small" style={{ marginBottom: 16 }}>
            <Row gutter={16}>
              <Col span={24}>
                <Form.Item
                  name="url"
                  label="请求URL"
                  rules={[{ required: true, message: '请输入请求URL' }]}
                >
                  <Input placeholder="例如: http://localhost:8081/api/hello" />
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item
                  name="method"
                  label="请求方法"
                  rules={[{ required: true, message: '请选择请求方法' }]}
                >
                  <Select>
                    <Option value="GET">GET</Option>
                    <Option value="POST">POST</Option>
                    <Option value="PUT">PUT</Option>
                    <Option value="DELETE">DELETE</Option>
                  </Select>
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item name="headers" label="请求头 (JSON格式)">
                  <Input.TextArea placeholder='{"Content-Type": "application/json"}' rows={3} />
                </Form.Item>
              </Col>
              <Col span={24}>
                <Form.Item name="body" label="请求体">
                  <Input.TextArea placeholder="请求体内容" rows={4} />
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item
                  name="connectTimeout"
                  label="连接超时 (ms)"
                  rules={[{ required: true, message: '请输入连接超时时间' }]}
                >
                  <InputNumber min={1000} max={60000} style={{ width: '100%' }} />
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item
                  name="responseTimeout"
                  label="响应超时 (ms)"
                  rules={[{ required: true, message: '请输入响应超时时间' }]}
                >
                  <InputNumber min={1000} max={120000} style={{ width: '100%' }} />
                </Form.Item>
              </Col>
            </Row>
          </Card>

          <Card title="并发配置" size="small" style={{ marginBottom: 16 }}>
            <Row gutter={16}>
              <Col span={12}>
                <Form.Item
                  name="threadCount"
                  label="并发线程数"
                  rules={[{ required: true, message: '请输入并发线程数' }]}
                >
                  <InputNumber min={1} max={1000} style={{ width: '100%' }} />
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item
                  name="loopCount"
                  label="循环次数"
                  rules={[{ required: true, message: '请输入循环次数' }]}
                >
                  <InputNumber min={1} max={10000} style={{ width: '100%' }} />
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item
                  name="rampUpSeconds"
                  label="Ramp-up时间 (秒)"
                  rules={[{ required: true, message: '请输入Ramp-up时间' }]}
                >
                  <InputNumber min={0} max={3600} style={{ width: '100%' }} />
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item name="instantStart" label="瞬时启动" valuePropName="checked">
                  <Switch />
                </Form.Item>
              </Col>
            </Row>
          </Card>

          <Card title="监控配置" size="small" style={{ marginBottom: 16 }}>
            <Row gutter={16}>
              <Col span={24}>
                <Form.Item name="prometheusUrl" label="Prometheus地址">
                  <Input placeholder="例如: http://localhost:9090" />
                </Form.Item>
              </Col>
            </Row>
          </Card>

          <Form.Item>
            <Button
              type="primary"
              htmlType="submit"
              loading={loading}
              icon={<PlayCircleOutlined />}
              size="large"
            >
              开始压测
            </Button>
          </Form.Item>
        </Form>
      </Card>

      <Modal
        title="压测执行中"
        open={testStatusModalVisible}
        onCancel={handleCloseModal}
        footer={null}
        closable={false}
      >
        {testStatus && (
          <div>
            <p>进度: {testStatus.progress}</p>
            <Progress percent={percent} status={testStatus.running ? 'active' : 'success'} />
            <p style={{ marginTop: 16 }}>
              已完成: {testStatus.completedRequests} / {testStatus.totalRequests}
            </p>
          </div>
        )}
      </Modal>
    </div>
  )
}
