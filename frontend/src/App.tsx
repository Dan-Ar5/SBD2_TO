import { BrowserRouter as Router, Routes, Route } from "react-router";

export default function App() {
    return (
        <>
            <Router>
                <Routes>
                    <Route path="/" element={<>home</>} />
                </Routes>
            </Router>
        </>
    );
}
