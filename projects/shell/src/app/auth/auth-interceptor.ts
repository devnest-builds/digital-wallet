import { HttpInterceptorFn } from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const rawToken =
  typeof sessionStorage !== 'undefined'
    ? sessionStorage.getItem('access_token')
    : null;

const token = rawToken?.trim();

  if (!token) {
    return next(req);
  }

  console.log('Token diagnostic:', {
    length: token.length,
    startsWithQuote: /^["'‘’]/.test(token),
    firstCharacterCode: token.charCodeAt(0),
    containsCurlyQuote: /[\u2018\u2019]/.test(token)
  });

  const authorization = `Bearer ${token}`;

console.log(
  'AUTH HEADER CODE POINTS:',
  [...authorization.slice(0, 12)].map(c => c.codePointAt(0))
);
  const authReq = req.clone({
    setHeaders: {
      Authorization: `Bearer ${token}`,
    },
  });

  return next(authReq);
};
