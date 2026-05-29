import {Navigate} from "react-router-dom";


function ProtectedRoute({children}){
    function isLogged(){
        return !(sessionStorage.getItem("username") === null ||
            sessionStorage.getItem("password") === null);

    }

    return isLogged() ? children : <Navigate to={"/"}/>;
}

export default ProtectedRoute;