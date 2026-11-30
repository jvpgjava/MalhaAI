import { HttpInterceptorFn } from '@angular/common/http';

import { environment } from '../../../environments/environment';

export const apiBaseInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith('/api')) {
    return next(req);
  }
  const base = environment.apiUrl.replace(/\/+$/, '');
  return next(req.clone({ url: `${base}${req.url}` }));
};
