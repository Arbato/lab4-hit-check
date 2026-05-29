import {BrowserRouter, Route, Routes} from "react-router-dom";
import WelcomePage from "./pages/WelcomePage";
import MainPage from "./pages/MainPage";
import NotFoundPage from "./pages/NotFoundPage";
import ProtectedRoute from "./util/ProtectedRoute";

function App() {

    return (
        <div className="App">
            <BrowserRouter>
                <Routes>
                    <Route index element={<WelcomePage/>}/>
                    <Route path="/" element={<WelcomePage/>}/>
                    <Route path="/mainPage" element={<ProtectedRoute><MainPage/></ProtectedRoute>}/>
                    <Route path="*" element={<NotFoundPage/>}/>
                </Routes>
            </BrowserRouter>
        </div>
     );
}

export default App;
