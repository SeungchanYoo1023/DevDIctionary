import React, { Children, createContext, useState } from 'react'

export const authContext = createContext(null);

function AuthProvider({children}) {
    let [logIn, setLogin] = useState(false);

    function logInOut(){
        setLogin(pref=> !pref)
    }
  return (
    <authContext.Provider value={{logIn, logInOut}}>
        {children}
    </authContext.Provider>
  )
}

export default AuthProvider