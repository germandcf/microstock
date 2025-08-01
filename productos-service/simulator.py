from http.server import HTTPServer, BaseHTTPRequestHandler
import json
import urllib.parse

class SimpleInventoryService(BaseHTTPRequestHandler):
    def do_GET(self):
        # Simular respuesta para obtener inventario
        if self.path.startswith('/api/v1/inventory/'):
            product_id = self.path.split('/')[-1]
            if product_id.isdigit():
                response_data = {
                    "producto_id": int(product_id),
                    "cantidad": 10
                }
                self.send_response(200)
                self.send_header('Content-Type', 'application/json')
                self.end_headers()
                self.wfile.write(json.dumps(response_data).encode())
            else:
                self.send_response(400)
                self.end_headers()
        else:
            self.send_response(404)
            self.end_headers()

    def do_PUT(self):
        # Simular respuesta para compra de producto
        if self.path.endswith('/purchase'):
            content_length = int(self.headers['Content-Length'])
            post_data = self.rfile.read(content_length)
            data = json.loads(post_data.decode('utf-8'))

            product_id = self.path.split('/')[-2]
            quantity = data.get('quantity', 0)

            response_data = {
                "message": f"Compra procesada para el producto {product_id} con cantidad {quantity}",
                "status": "success"
            }

            self.send_response(200)
            self.send_header('Content-Type', 'application/json')
            self.end_headers()
            self.wfile.write(json.dumps(response_data).encode())
        else:
            self.send_response(404)
            self.end_headers()

if __name__ == '__main__':
    server = HTTPServer(('localhost', 8082), SimpleInventoryService)
    print('Servidor de inventario simulado iniciado en http://localhost:8082')
    server.serve_forever()
