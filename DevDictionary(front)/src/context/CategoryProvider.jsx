import React, { createContext, useEffect, useState } from 'react'

export const categoryContext = createContext(null);

function categoryProvider({children}) {
  const [category, setCategory] = useState("전체 라이브러리");
    
        function changeCategory(e){
            setCategory(e.currentTarget.value);
        }
    
        useEffect(()=>{
            console.log(category)   
        },[category])
  return (
    <categoryContext.Provider value={{category, changeCategory}}>
        {children}
    </categoryContext.Provider>
  )
}

export default categoryProvider