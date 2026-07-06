import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { AppLayout } from './components/AppLayout';
import { Login } from './pages/Login';
import { Dashboard } from './pages/Dashboard';
import { Lists } from './pages/Lists';
import { ListDetails } from './pages/ListDetails';
import { Templates } from './pages/Templates';
import { TemplateEditor } from './pages/TemplateEditor';
import { Campaigns } from './pages/Campaigns';
import { CampaignCreator } from './pages/CampaignCreator';
import { CampaignReport } from './pages/CampaignReport';
import { Settings } from './pages/Settings';

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<Login />} />
        
        <Route path="/" element={<AppLayout />}>
          <Route index element={<Dashboard />} />
          <Route path="campaigns" element={<Campaigns />} />
          <Route path="campaigns/new" element={<CampaignCreator />} />
          <Route path="campaigns/:id/edit" element={<CampaignCreator />} />
          <Route path="campaigns/:id/report" element={<CampaignReport />} />
          <Route path="lists" element={<Lists />} />
          <Route path="lists/:id" element={<ListDetails />} />
          <Route path="templates" element={<Templates />} />
          <Route path="templates/new" element={<TemplateEditor />} />
          <Route path="templates/:id/edit" element={<TemplateEditor />} />
          <Route path="settings" element={<Settings />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;
