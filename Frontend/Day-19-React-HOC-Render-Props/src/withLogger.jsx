import { useEffect } from "react";

export function withLogger(WrappedComponent, label) {
  return function LoggedComponent(props) {
    useEffect(() => {
      console.log(`[withLogger] Mounted ${label}`, props);
    }, [props]);
    return <WrappedComponent {...props} />;
  };
}

export function DataProvider({ items, render }) {
  return <div>{render(items)}</div>;
}
