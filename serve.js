const http = require('http');
const fs = require('fs');
const path = require('path');

const PORT = 8777;
const file = path.join(__dirname, 'preview.html');

http.createServer((req, res) => {
  fs.readFile(file, (err, data) => {
    if (err) {
      res.writeHead(404);
      res.end('preview.html not found');
      return;
    }
    res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8' });
    res.end(data);
  });
}).listen(PORT, '127.0.0.1', () => {
  console.log('Preview server running at http://127.0.0.1:' + PORT);
});
