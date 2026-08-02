import React from "react";
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";

import Login from "./pages/Login";

import Dashboard from "./pages/Dashboard";
import Register1 from "./pages/Register1";
import AWSConnection from "./pages/AWSConnection";
import Profile from "./pages/Profile";
import Analytics from "./pages/Analytics";
import Reports from "./pages/Reports";
import Simulator from "./pages/Simulator";

export default class App extends React.Component{
  render(){
    return(
      <BrowserRouter>
       <Routes>
                <Route path="/" element={<Navigate to="/login" />} />
                <Route path="/login" element={<Login />} />
                <Route path="/register1" element={<Register1 />} />
                <Route path="/dashboard" element={<Dashboard />} />
                <Route path="/aws" element={<AWSConnection />} />
                <Route path="/profile" element={<Profile />} />
                <Route path="/analytics" element={<Analytics />} />
                <Route path="/reports" element={<Reports />} />
                <Route path="/simulator" element={<Simulator />} />
        </Routes>
      </BrowserRouter>
    )

  }
}
