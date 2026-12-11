import { routes, deploymentEnv, type VercelConfig } from '@vercel/config/v1';

export const config: VercelConfig = {
  routes: [
    routes.rewrite(
        '/api/(.*)',
        'https://back-end-production-1ceba517.up.railway.app//$1',
        {
          requestHeaders: {
            'x-archmap-gateway-key': deploymentEnv('ARCHMAP_GATEWAY_SECRET'),
          },
        },
    ),

    { handle: 'filesystem' },

    {
      src: '/(.*)',
      dest: '/index.html',
    },
  ],
};