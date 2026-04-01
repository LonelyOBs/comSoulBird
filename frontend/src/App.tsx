import { Routes, Route, useNavigate, useLocation } from 'react-router-dom'
import { Layout, Menu, theme } from 'antd'
import { useState, useEffect } from 'react'
import {
  PlayCircleOutlined,
  HistoryOutlined,
} from '@ant-design/icons'
import TestConfig from './pages/TestConfig'
import TestHistory from './pages/TestHistory'
import ReportDetail from './pages/ReportDetail'

const { Header, Content, Sider } = Layout

function App() {
  const navigate = useNavigate()
  const location = useLocation()
  const [collapsed, setCollapsed] = useState(false)
  
  const {
    token: { colorBgContainer, borderRadiusLG },
  } = theme.useToken()

  const getCurrentKey = () => {
    const path = location.pathname
    if (path === '/' || path === '/config') return 'config'
    if (path === '/history') return 'history'
    if (path.startsWith('/report/')) return 'history'
    return 'config'
  }

  const menuItems = [
    {
      key: 'config',
      icon: <PlayCircleOutlined />,
      label: '压测配置',
    },
    {
      key: 'history',
      icon: <HistoryOutlined />,
      label: '历史报告',
    },
  ]

  const handleMenuClick = ({ key }: { key: string }) => {
    if (key === 'config') {
      navigate('/config')
    } else if (key === 'history') {
      navigate('/history')
    }
  }

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider collapsible collapsed={collapsed} onCollapse={setCollapsed}>
        <div style={{ height: 64, margin: 16, background: 'rgba(255, 255, 255, 0.2)' }} />
        <Menu
          theme="dark"
          selectedKeys={[getCurrentKey()]}
          mode="inline"
          items={menuItems}
          onClick={handleMenuClick}
        />
      </Sider>
      <Layout>
        <Header style={{ padding: 0, background: colorBgContainer }}>
          <div style={{ padding: '0 24px', fontSize: '18px', fontWeight: 'bold' }}>
            灵雀性能压测助手
          </div>
        </Header>
        <Content style={{ margin: '24px 16px', padding: 24, minHeight: 280, background: colorBgContainer, borderRadius: borderRadiusLG }}>
          <Routes>
            <Route path="/" element={<TestConfig />} />
            <Route path="/config" element={<TestConfig />} />
            <Route path="/history" element={<TestHistory />} />
            <Route path="/report/:testUuid" element={<ReportDetail />} />
          </Routes>
        </Content>
      </Layout>
    </Layout>
  )
}

export default App
